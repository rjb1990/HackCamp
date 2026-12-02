
package repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.Message;
import model.MessageStatus;

public interface MessageRepository {
    public Message save(Message message);
    public Optional<Message> findById(UUID id);
    public List<Message> findAll();
    public long countByStatus(MessageStatus status);
}