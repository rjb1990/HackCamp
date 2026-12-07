package com.dematic.broker.model;
// Record representing the result of processing a message, including its status and any relevant details.
public record ProcessingResult(String messageId, MessageStatus messageStatus, String destination, String reason) 
{
    // Record representing the result of processing a message.
    // messageId: Unique identifier for the message.
    // messageStatus: Status of the message after processing.
    // destination: Destination of the message.
    // reason: Reason for the status, if applicable.
}
