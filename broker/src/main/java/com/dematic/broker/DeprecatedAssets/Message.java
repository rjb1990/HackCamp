// // package com.dematic.broker.DeprecatedAssets;
// // import java.time.LocalDateTime;
// // import java.util.UUID;

// // import com.dematic.broker.model.MessageStatus;

// public class Message {
//     private UUID id;
//     private String type;
//     private String payload;
//     private MessageStatus status;
//     private LocalDateTime recievedAt;

//     public Message() {
//         id = UUID.randomUUID();
//         type = "Order";
//         payload = "This is an order!";
//         status = MessageStatus.RECEIVED;
//         recievedAt = LocalDateTime.now();
//     }

//     public UUID getId() {
//         return id;
//     }

//     public void setId(UUID id) {
//         this.id = id;
//     }

//     public String getType() {
//         return type;
//     }

//     public void setType(String type) {
//         this.type = type;
//     }

//     public String getPayload() {
//         return payload;
//     }

//     public void setPayload(String payload) {
//         this.payload = payload;
//     }

//     public MessageStatus getStatus() {
//         return status;
//     }

//     public void setStatus(MessageStatus status) {
//         this.status = status;
//     }

//     public LocalDateTime getRecievedAt() {
//         return recievedAt;
//     }

//     public void setRecievedAt(LocalDateTime recievedAt) {
//         this.recievedAt = recievedAt;
//     }
// }