
package com.dematic.broker.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class InferenceResult {
    private UUID id;
    private UUID messageId;
    private String summary;
    private String suggestion;
    private LocalDateTime createdAt;
}