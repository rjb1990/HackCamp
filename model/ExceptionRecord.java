
import java.time.LocalDateTime;
import java.util.UUID;

class ExceptionRecord {
    UUID id;
    UUID messageId;
    String reason;
    ExceptionStatus status;
    LocalDateTime createdAt;
}