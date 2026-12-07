package com.dematic.broker.controller;

import java.util.List;
import java.util.UUID;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.dematic.broker.service.MessageBrokerService;
import com.dematic.broker.service.AuditService;
import com.dematic.broker.model.MessageRecord;
import com.dematic.broker.model.ProcessingResult;
import com.dematic.broker.model.ExceptionRecord;
import com.dematic.broker.model.Message;
import com.dematic.broker.model.InboundMessage;
import com.dematic.broker.repository.MessageRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@RestController 
@RequestMapping("/api")
public class MessageController {

    // Fields
    private final MessageBrokerService brokerService;
    private final MessageRepository messages;
    private final AuditService audit;
    private final ObjectMapper objectMapper;

    // Constructor
    public MessageController(MessageBrokerService brokerService, MessageRepository messages, AuditService audit, ObjectMapper objectMapper) {
        this.brokerService = brokerService;
        this.messages = messages;
        this.audit = audit;
        this.objectMapper = objectMapper;
    }

    // Methods

    /**
     * Receives a new message and processes it through MessageBrokerService.
     * If there is a problem with the body converting to a JSON object, it
     * is still processed but as malformed.
     * 
     * @param body
     * @return ResponseEntity<ProcessingResult>
     */
    @PostMapping("/messages")
    public ResponseEntity<ProcessingResult> receive(@RequestBody String body) {
        JsonNode json;
        try {
            json = ObjectMapper.readTree(body);
            // Checks if the request body is a JSON object
            if (json == null || !json.isObject())
                return ResponseEntity.accepted().body(brokerService.processMalformed(body, "Request body must be a JSON object"));
        }
        // If there is a problem with the JSON object
        catch (JsonProcessingException e) {
            return ResponseEntity.accepted().body(broker.processMalformed(body, e.getOriginalMessage()));
        }
        // Convert JSON object into an InboundMessage
        // then return the process of the message
        InboundMessage incoming = objectMapper.convertValue(json, InboundMessage.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(brokerService.process(incoming));
    }

    /**
     * Lists messages with optional filtering of type and or status
     * with pagination.
     * 
     * @param type
     * @param status
     * @param page
     * @param size
     * @return Map
     */
    @GetMapping("/messages")
    public Map<String, Object> list(@RequestParam(required = false) String type,
                                    @RequestParam(required = false) String status,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "50") int size) {
        // Checks if pagination is not negative
        if (page < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page must be zero or greater");
        // Checks if size of pagination is the wanted size; between 1 and 100
        if (size < 1 || size > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Size must be between 1 and 100");
        // Returned paginated list of messages
        return Map.of("items", messages.findRecent(type, status, size, page * size), "page", page, "size", size);
    }
    
    /**
     * Retrives details of a specific message from its ID.
     * Returned with message is audit history of message.
     * 
     * @param id
     * @return Map
     */
    @GetMapping("/messages/{id}")
    public Map<String, Object> details(@PathVariable String id) {
        MessageRecord message = messages.findBy(id)
            // If the message of this ID exists or not
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found"));
        return Map.of("messages", message, "audit", audit.history(id));
    }
    

    public List<ExceptionRecord> listExceptions() {

    }

    public void retryException(UUID id) {

    }
}