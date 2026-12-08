package com.dematic.broker.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.dematic.broker.model.ExceptionRecord;
import com.dematic.broker.repository.ExceptionRepository;
import com.dematic.broker.repository.MessageRepository;
import com.dematic.broker.service.AuditService;
import com.dematic.broker.service.MessageBrokerService;

@RestController
@RequestMapping("/api/exceptions")
public class ExceptionController 
{
    private final ExceptionRepository exceptions;
    private final MessageRepository messages;
    private final MessageBrokerService broker;
    private final AuditService audit;

    public ExceptionController(ExceptionRepository exceptions, MessageRepository messages,
                               MessageBrokerService broker, AuditService audit) 
    {
        this.exceptions = exceptions;
        this.messages = messages;
        this.broker = broker;
        this.audit = audit;
    }

    /**
     * Lists the exceptions filtered by status
     * 
     * @param status
     * @return Map
     */
    @GetMapping
    public Map<String, Object> list(@RequestParam(required = false) String status)
    {
        // Not sure how these Maps should be formatted?
        return Map.of("exceptions", exceptions.findAll(status), "status", status);
    }

    /**
     * Retrives details of a specific exception.
     * 
     * @param id
     * @return Map
     */
    @GetMapping("/{id}")
    public Map<String, Object> details(@PathVariable Long id)
    {
        ExceptionRecord exception = exceptions.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exception not found"));
        return Map.of("exceptions", exception, "id", id);
    }
    
    @PostMapping("/{id}/retry")
    public void retry(@PathVariable Long id)
    {
        // Not sure what it is I actually have to do here
        // Either its changing the status of the exception
        // to retry or its actually retrying the exception
        // idk
    }

    @PostMapping("/{id}/reject")
    public void reject(@PathVariable Long id)
    {
        // Same for this method as above
    }

    private String sanitisedPayload(String payload)
    {
        return payload;
    }

    public record RetryRequest(com.fasterxml.jackson.databind.JsonNode message)
    {

    }
}