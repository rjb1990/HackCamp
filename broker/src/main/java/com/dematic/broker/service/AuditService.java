package com.dematic.broker.service;
// Service for recording and retrieving audit records for messages
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.dematic.broker.model.AuditRecord;
import com.dematic.broker.repository.AuditRepository;

@Service // Marks this class as a Spring service component for dependency injection
public class AuditService // Service class for handling audit operations related to messages
{
    private final AuditRepository repository;
    // Constructor for injecting the audit repository dependency
    public AuditService(AuditRepository repository) 
    {
        this.repository = repository;
    }
    // Records an audit action for the specified message with the given details and timestamp
    public void record(String messageId, String action, String details) 
    {
        repository.record(messageId, action, details, Instant.now().toString());
    } // End of record method

    public List<AuditRecord> history(String messageId) 
    {
        return repository.findForMessage(messageId);
    } // End of history method
}
