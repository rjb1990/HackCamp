
package com.dematic.broker.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class ExceptionRecord {
    private UUID id;
    private UUID messageId;
    private String reason;
    private ExceptionStatus status;
    private LocalDateTime createdAt;
}