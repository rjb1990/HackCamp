package com.dematic.broker.model;
// Model class representing an exception record for message processing
public record ExceptionRecord(
    // Unique identifier for the exception record.
    long id,
    String messageID,
    String reason,
    ExceptionStatus status,
    String aiSuggestion, // Deprecated unless otherwise instructed to include.
    String correctedPayload,
    String createdAt,
    String resolvedAt)
    // Constructor for the exception record.
    // All fields are required and must be provided when creating an instance of ExceptionRecord.
{

}