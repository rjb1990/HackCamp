
import java.time.LocalDateTime;
import java.util.UUID;

class Message {
    UUID id;
    String type;
    String payload;
    MessageStatus status;
    LocalDateTime recievedAt;
}