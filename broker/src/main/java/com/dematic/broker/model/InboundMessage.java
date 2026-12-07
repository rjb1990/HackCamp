package com.dematic.broker.model;

import com.fasterxml.jackson.databind.JsonNode; // Importing JsonNode to represent the payload of the inbound message.

public record InboundMessage(String messageId, String type, String source, String timestamp, JsonNode payload) 
{
    // Record representing an inbound message with metadata and payload.
    // messageId: Unique identifier for the message.
    // type: Type of the message.
    // source: Source of the message.
    // timestamp: Timestamp when the message was created.
    // payload: JSON payload of the message.
}
