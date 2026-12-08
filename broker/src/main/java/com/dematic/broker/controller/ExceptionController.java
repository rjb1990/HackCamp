package com.dematic.broker.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
      @GetMapping
    public Map<String, Object> list(@RequestParam(required = false) String status)
    {
        return Map.of("status", status);
    }

    @GetMapping("/{id}")
    public Map<String, Object> details(@PathVariable Long id)
    {
        return Map.of("id", id);
    }
    
    @PostMapping("/{id}/retry")
    public void retry(@PathVariable Long id)
    {

    }

    @PostMapping("/{id}/reject")
    public void reject(@PathVariable Long id)
    {

    }

    private String sanitisedPayload(String payload)
    {
        return payload;
    }

    public record RetryRequest(com.fasterxml.jackson.databind.JsonNode message)
    {

    }
}