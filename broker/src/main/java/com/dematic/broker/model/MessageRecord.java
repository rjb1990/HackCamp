package com.dematic.broker.model;
// Record representing a message with its metadata and processing details.
// id: Unique identifier for the message.
// messageType: Type of the message.
// source: Source of the message.
// payload: Payload of the message.
// status: Processing status of the message.
// destination: Destination of the message.
// receivedAt: Timestamp when the message was received.
// processedAt: Timestamp when the message was processed.
// processedDuration: Duration taken to process the message.
public record MessageRecord(
    String id, 
    String messageType, 
    String source, 
    String payload, 
    MessageStatus status, 
    String destination, 
    String receivedAt, 
    String processedAt, 
    Long processedDuration) 
    {
    // Additional methods or logic related to the message record can be added here, but are currently not needed due to the staging of the application and development timeframe.
}
