package com.dematic.broker.model;
// Enum representing the status of an exception record.
public enum ExceptionStatus { // Possible statuses for an exception record.
    OPEN,
    ANALYSED,
    RETRY,
    RESOLVED,
    REJECTED
}