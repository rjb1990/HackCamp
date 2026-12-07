package com.dematic.broker.model;
// Model class representing an audit record for message actions
// Contains the ID, message ID, action performed, details, and creation timestamp
public record AuditRecord(long id, String messageID, String action, String details, String createdAt) 
{
    public AuditRecord(long id, String messageID, String action, String details, String createdAt) 
    // Constructor with validation for non-null and non-blank fields
    {
        if (messageID == null || messageID.isBlank()) {
            throw new IllegalArgumentException("MessageID cannot be null or blank");
            // Throws an exception if messageID is null or blank
        }
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Action cannot be null or blank");
            // Throws an exception if action is null or blank
        }
        if (details == null || details.isBlank()) {
            throw new IllegalArgumentException("Details cannot be null or blank");
            // Throws an exception if details is null or blank
        }
        if (createdAt == null || createdAt.isBlank()) {
            throw new IllegalArgumentException("CreatedAt cannot be null or blank");
            // Throws an exception if createdAt is null or blank
        }
        this.id = id;
        this.messageID = messageID;
        this.action = action;
        this.details = details;
        this.createdAt = createdAt;
        // Sets the fields after validation
    }
}
