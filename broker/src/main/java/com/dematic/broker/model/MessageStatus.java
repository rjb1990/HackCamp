
package com.dematic.broker.model;
// Enum representing the various statuses a message can have during its lifecycle.
// RECEIVED: Message has been received.
// VALIDATED: Message has been validated.
// ROUTED: Message has been routed to the appropriate destination.
// DELIVERED: Message has been delivered.
// EXCEPTION: An exception occurred while processing the message.
// REJECTED: Message has been rejected.
// COMPLETED: Message processing is completed.
// CANCELLED: Message processing has been cancelled.
public enum MessageStatus 
{
    RECEIVED,
    VALIDATED,
    ROUTED,
    DELIVERED,
    EXCEPTION,
    REJECTED,
    COMPLETED,
    CANCELLED
}