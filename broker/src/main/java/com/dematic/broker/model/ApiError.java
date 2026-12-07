package com.dematic.broker.model;
// Model class representing an API error response
import java.time.Instant;
// Contains the timestamp of when the error occurred
public record ApiError (String error, String message, String timestamp)  // Constructor with error, message, and timestamp
{
    public ApiError(String error, String message) // Constructor with error and message, sets timestamp to current time
    {
        this(error, message, Instant.now().toString()); // Sets the timestamp to the current time
    }
}
