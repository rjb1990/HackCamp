package com.dematic.broker.service;

import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.dematic.broker.model.InboundMessage;
import com.dematic.broker.model.MessageRecord;
import com.dematic.broker.model.MessageStatus;
import com.dematic.broker.model.ProcessingResult;
import com.dematic.broker.model.RoutingRule;
import com.dematic.broker.repository.ExceptionRepository;
import com.dematic.broker.repository.MessageRepository;

/**
 * Coordinates message intake, validation, routing, delivery, retries, and exception handling.
 *
 * <h2>Processing flow</h2>
 * <ol>
 *   <li>Persist the incoming message and record its receipt.</li>
 *   <li>Validate the message and find an enabled routing rule.</li>
 *   <li>Deliver the payload, or record an exception when processing cannot continue.</li>
 * </ol>
 *
 * <h2>Transactions</h2>
 * Public operations that modify message state run within a database transaction.
 */
@Service
public class MessageBrokerService {
    // Keep the processing collaborators required to persist, validate, route, deliver, and audit messages.
    private final MessageRepository messages;
    private final ExceptionRepository exceptions;
    private final ValidationService validation;
    private final RuleEngine ruleEngine;
    private final EndpointService endpoints;
    private final AuditService audit;
    private final ObjectMapper objectMapper;

    /**
     * Creates the broker service with its persistence and processing collaborators.
     *
     * @param messages repository for message records and processing state
     * @param exceptions repository for exception records and resolution state
     * @param validation service that checks incoming messages
     * @param ruleEngine service that selects a routing rule for a message type
     * @param endpoints service that delivers payloads to destinations
     * @param audit service that records message lifecycle events
     * @param objectMapper mapper used to serialize and deserialize JSON payloads
     */
    public MessageBrokerService(MessageRepository messages, ExceptionRepository exceptions,
                                ValidationService validation, RuleEngine ruleEngine, EndpointService endpoints,
                                AuditService audit, ObjectMapper objectMapper) {
        // Store the injected collaborators for use throughout this service's processing operations.
        this.messages = messages;
        this.exceptions = exceptions;
        this.validation = validation;
        this.ruleEngine = ruleEngine;
        this.endpoints = endpoints;
        this.audit = audit;
        this.objectMapper = objectMapper;
    }

    /**
     * Accepts and processes a validly formed inbound message.
     *
     * <p>Generates an ID when one is not supplied, applies defaults to missing type and source,
     * and rejects IDs that already exist. Processing failures are recorded as exceptions.</p>
     *
     * @param incoming message submitted to the broker
     * @return the resulting delivery or exception status
     * @throws ResponseStatusException with {@code 409 CONFLICT} if the message ID already exists
     */
    @Transactional
    public ProcessingResult process(InboundMessage incoming) {
        // Preserve the caller's ID when present; otherwise generate one for this message.
        String id = incoming.messageId() == null || incoming.messageId().isBlank()
                ? UUID.randomUUID().toString() : incoming.messageId();
        // Use explicit fallback values so missing type and source can still be recorded consistently.
        String type = incoming.type() == null || incoming.type().isBlank() ? "UNKNOWN" : incoming.type();
        String source = incoming.source() == null || incoming.source().isBlank() ? "UNKNOWN" : incoming.source();
        // Store the payload as JSON and start the elapsed-time measurement before persistence.
        String payload = serialize(incoming.payload());
        Instant start = Instant.now();
        // Fail early for the common duplicate case before attempting an insert.
        if (messages.exists(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A message with this messageId already exists");
        }
        try {
            // Persist first so subsequent lifecycle updates refer to an existing message.
            messages.insert(id, type, source, payload, start.toString());
        } catch (DataAccessException exception) {
            // Translate a concurrent duplicate insert into the same client-facing conflict response.
            if (isDuplicateId(exception)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A message with this messageId already exists");
            }
            // Do not hide database errors unrelated to duplicate IDs.
            throw exception;
        }
        // Record acceptance before beginning validation and downstream processing.
        audit.record(id, "RECEIVED", "Message accepted from " + source);
        // Continue through validation, routing, and delivery using the normalized message metadata.
        return continueProcessing(id, type, source, incoming.payload(), start, null);
    }

    /**
     * Records a request body that could not be parsed as JSON and creates an exception for it.
     *
     * @param rawBody original request body
     * @param reason parsing failure details
     * @return the resulting exception status
     */
    @Transactional
    public ProcessingResult processMalformed(String rawBody, String reason) {
        // Give malformed requests an ID so their raw body and exception can be tracked.
        String id = UUID.randomUUID().toString();
        Instant start = Instant.now();
        // Persist the original body without parsing it, marking its type and source as unknown.
        messages.insert(id, "MALFORMED_JSON", "UNKNOWN", rawBody, start.toString());
        // Record receipt, then use the standard failure path to update status and create an exception.
        audit.record(id, "RECEIVED", "Malformed ingress body captured");
        return fail(id, "Malformed JSON: " + reason, start, null);
    }

    /**
     * Retries an open exception using a supplied correction, a previously saved correction,
     * or the original stored payload, in that order.
     *
     * @param exceptionId exception record to retry
     * @param correctedPayload optional corrected inbound message encoded as JSON
     * @return the resulting delivery or exception status
     * @throws ResponseStatusException with {@code 404 NOT_FOUND} if the exception or message
     *         does not exist, or {@code 409 CONFLICT} if the exception is already closed
     */
    @Transactional
    public ProcessingResult retry(long exceptionId, String correctedPayload) {
        // Resolve the exception first so missing IDs produce a not-found response.
        var exception = exceptions.findById(exceptionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exception not found"));
        // Closed exceptions are terminal and cannot be submitted for another retry.
        if (exception.status().name().equals("RESOLVED") || exception.status().name().equals("REJECTED")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only open exceptions can be retried");
        }
        // Load the message associated with this exception; a missing record indicates inconsistent state.
        MessageRecord original = messages.findById(exception.messageId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found"));
        // Use the original stored body only when neither a new correction nor a saved correction exists.
        boolean usingOriginal = (correctedPayload == null || correctedPayload.isBlank())
                && exception.correctedPayload() == null;
        // A newly supplied correction takes precedence over a previously saved correction.
        String content = correctedPayload == null || correctedPayload.isBlank()
                ? exception.correctedPayload() : correctedPayload;
        InboundMessage corrected;
        if (usingOriginal) {
            // Rebuild the inbound message from its stored metadata and payload.
            JsonNode originalPayload = readJson(original.payload(), "Stored message payload is not valid JSON");
            corrected = new InboundMessage(original.id(), original.messageType(), original.source(),
                    original.receivedAt(), originalPayload);
        } else {
            // Parse the selected correction and require an object that maps to an inbound message.
            JsonNode root = readJson(content, "Corrected message must be valid JSON");
            if (!root.isObject()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Corrected message must be a JSON object");
            }
            corrected = objectMapper.convertValue(root, InboundMessage.class);
            // Save only a correction supplied in this request, not one that was already stored.
            if (correctedPayload != null && !correctedPayload.isBlank()) {
                exceptions.setCorrectedPayload(exceptionId, content);
            }
        }
        // Refresh the persisted retry metadata, applying the same fallback used for new messages.
        messages.updateRetryMetadata(original.id(),
                corrected.type() == null || corrected.type().isBlank() ? "UNKNOWN" : corrected.type(),
                corrected.source() == null || corrected.source().isBlank() ? "UNKNOWN" : corrected.source());
        // Start a fresh elapsed-time measurement for this retry attempt.
        Instant start = Instant.now();
        // Record the operator action before re-entering the shared processing flow.
        audit.record(original.id(), "RETRY_REQUESTED", "Operator requested retry for exception " + exceptionId);
        // Reuse the original message ID and exception record so success resolves, or failure updates, that record.
        return continueProcessing(original.id(), corrected.type(), corrected.source(), corrected.payload(),
                start, exceptionId);
    }

    /**
     * Marks an open exception as rejected and updates its message and audit history.
     *
     * @param exceptionId exception record to reject
     * @throws ResponseStatusException with {@code 404 NOT_FOUND} if the exception does not exist,
     *         or {@code 409 CONFLICT} if it is no longer open
     */
    @Transactional
    public void reject(long exceptionId) {
        // Load the exception so the associated message can be updated after rejection.
        var exception = exceptions.findById(exceptionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exception not found"));
        // Resolve atomically as rejected; a false result means another action already closed it.
        if (!exceptions.resolve(exceptionId, com.hackcamp.broker.model.ExceptionStatus.REJECTED, Instant.now().toString())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Exception is no longer open");
        }
        // Mark the related message rejected with no delivery destination and no processing duration.
        messages.updateProcessing(exception.messageId(), MessageStatus.REJECTED, null, Instant.now().toString(), 0);
        // Preserve the operator's decision in the message audit trail.
        audit.record(exception.messageId(), "REJECTED", "Operator rejected exception " + exceptionId);
    }

    /**
     * Validates a message, routes it, and records the result of delivery.
     *
     * <p>Validation, routing, and delivery failures are delegated to {@link #fail}.</p>
     *
     * @param id persisted message ID
     * @param type message type used for validation and routing
     * @param source message source
     * @param payload message body
     * @param start processing start time used to calculate elapsed time
     * @param exceptionId existing exception to resolve or update, or {@code null} for a new message
     * @return the resulting delivery or exception status
     */
    private ProcessingResult continueProcessing(String id, String type, String source, JsonNode payload,
                                                Instant start, Long exceptionId) {
        // Build the normalized message shape expected by the validator.
        InboundMessage message = new InboundMessage(id, type, source, null, payload);
        // Stop immediately when validation returns an error, recording it through the common failure path.
        String validationError = validation.validate(message);
        if (validationError != null) return fail(id, validationError, start, exceptionId);

        // Record successful validation before looking up a destination.
        audit.record(id, "VALIDATED", "Required fields and message-specific values are valid");
        // Find an enabled rule for the message type; no match is a processing exception.
        Optional<RoutingRule> match = ruleEngine.route(type);
        if (match.isEmpty()) return fail(id, "No enabled routing rule matches " + type, start, exceptionId);

        // Extract the selected rule after confirming that one exists.
        RoutingRule rule = match.get();
        // Treat an unsuccessful delivery as an exception and avoid marking the message delivered.
        if (!endpoints.deliver(rule.destination(), payload)) {
            return fail(id, "Simulated delivery failed for destination " + rule.destination(), start, exceptionId);
        }

        // Capture completion time and clamp elapsed time to zero to guard against clock adjustments.
        Instant processed = Instant.now();
        long elapsed = Math.max(0, processed.toEpochMilli() - start.toEpochMilli());
        // Persist the successful status, selected destination, completion time, and duration.
        messages.updateProcessing(id, MessageStatus.DELIVERED, rule.destination(), processed.toString(), elapsed);
        // A successful retry closes the exception that initiated it.
        if (exceptionId != null) exceptions.resolve(exceptionId,
                com.hackcamp.broker.model.ExceptionStatus.RESOLVED, processed.toString());
        // Record delivery and return the successful processing result.
        audit.record(id, "DELIVERED", "Delivered to " + rule.destination());
        return new ProcessingResult(id, MessageStatus.DELIVERED, rule.destination(), null);
    }

    /**
     * Marks a message as exceptional, creates or updates its exception record, and audits the failure.
     *
     * @param id persisted message ID
     * @param reason explanation of the processing failure
     * @param start processing start time used to calculate elapsed time
     * @param existingExceptionId exception to update, or {@code null} to create a new exception
     * @return the resulting exception status and reason
     */
    private ProcessingResult fail(String id, String reason, Instant start, Long existingExceptionId) 
    {
        // Capture failure time and calculate a non-negative elapsed duration.
        Instant processed = Instant.now();
        long elapsed = Math.max(0, processed.toEpochMilli() - start.toEpochMilli());
        // Mark the message exceptional and clear any destination because delivery did not complete.
        messages.updateProcessing(id, MessageStatus.EXCEPTION, null, processed.toString(), elapsed);
        if (existingExceptionId == null) {
            // Create an exception record for a message that has not failed before.
            exceptions.insert(id, reason, processed.toString());
        } else {
            // Update the existing exception when this failure occurred during a retry.
            exceptions.updateReason(existingExceptionId, reason);
        }
        // Record the failure details and return them to the caller.
        audit.record(id, "EXCEPTION", reason);
        return new ProcessingResult(id, MessageStatus.EXCEPTION, null, reason);
    }

    /**
     * Serializes a JSON payload, using an empty JSON object for a null value.
     *
     * @param value payload to serialize
     * @return serialized JSON
     * @throws IllegalArgumentException if the payload cannot be serialized
     */
    private String serialize(JsonNode value) {
        // Represent a missing JSON payload as an empty object in persistent storage.
        if (value == null) return "{}";
        try {
            // Delegate JSON formatting to the configured Jackson mapper.
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            // Surface serialization failure as an argument error while retaining its cause.
            throw new IllegalArgumentException("Payload could not be serialized", e);
        }
    }

    /**
     * Parses JSON content and reports invalid or empty content as a bad request.
     *
     * @param content JSON content to parse
     * @param error message to include in the bad-request response
     * @return parsed JSON value
     * @throws ResponseStatusException with {@code 400 BAD_REQUEST} if the content is invalid or empty
     */
    private JsonNode readJson(String content, String error) {
        try {
            // Parse the supplied JSON text into a tree so callers can validate its shape.
            JsonNode value = objectMapper.readTree(content);
            // Jackson may return null for empty input; treat it as invalid request content.
            if (value == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, error);
            return value;
        } catch (JsonProcessingException e) {
            // Convert parser errors to the same client-facing response used for empty content.
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, error);
        }
    }

    /**
     * Checks whether a persistence error indicates a duplicate message ID.
     *
     * <p>Supports the PostgreSQL unique-violation state and SQLite's unique-constraint message.</p>
     *
     * @param exception data-access failure to inspect
     * @return {@code true} when the underlying error indicates a duplicate message ID
     */
    private boolean isDuplicateId(DataAccessException exception) {
        // Inspect the underlying database error rather than the Spring wrapper.
        Throwable cause = exception.getMostSpecificCause();
        // PostgreSQL reports unique-key violations with SQL state 23505.
        if (cause instanceof SQLException sqlException && "23505".equals(sqlException.getSQLState())) return true;
        // SQLite reports the violated table and column in its constraint message.
        String message = cause.getMessage();
        return message != null && message.contains("UNIQUE constraint failed: messages.id");
    }
}
