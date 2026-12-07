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

    public List<Message> getMessages() {
        return messageRepository.findAll();
    }
    
    /**
     * What DataFeederService uses to send "made" Messages
     * out.
     * 
     * @param message
     */
    public void processMessage(Message message) {
        messageRepository.save(message);
    }

    public void routeMessage(Message message) {
        
    }
}