package model;
import java.time.LocalDateTime;
import java.util.UUID;

public class Message {
    private UUID id;
    private String type;
    private String payload;
    private MessageStatus status;
    private LocalDateTime recievedAt;

    public Message() {
        id = UUID.randomUUID();
        type = "Order";
        payload = "This is an order!";
        status = MessageStatus.RECIEVED;
        recievedAt = LocalDateTime.now();
    }
}