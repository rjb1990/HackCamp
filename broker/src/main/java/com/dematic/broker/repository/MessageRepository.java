
package com.dematic.broker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import com.dematic.broker.model.MessageRecord;
import com.dematic.broker.model.MessageStatus;

@Repository
public class MessageRepository {
    @NonNull // Indicates that the ROW_MAPPER field should never be null
    private static final RowMapper<MessageRecord> ROW_MAPPER = (rs, row) -> new MessageRecord(
        rs.getString("id"),
        rs.getString("type"),
        rs.getString("source"),
        rs.getString("payload"),
        MessageStatus.valueOf(rs.getString("status")),
        rs.getString("destination"),
        rs.getString("recievedAt"),
        rs.getString("processedAt"),
        rs.getLong("processedDuration")
    );
    private final JdbcTemplate jdbc;

    public MessageRepository(JdbcTemplate jdbc) 
    {
        this.jdbc = jdbc; // Initialize the JDBC template with the provided instance
    }

    // public MessageRecord save(MessageRecord message) {}
  
    public long insert(String type, String payload, String recievedAt) {
        // Insert a new message record
        jdbc.update("INSERT INTO messages (type, payload, status, receivedAt) VALUES (?, ?, 'RECEIVED', ?)",
            type, payload, recievedAt
        ); // Execute the insert query with the provided parameters
        return jdbc.queryForObject("SELECT MAX(id) FROM messages WHERE payload = ?", Long.class, payload); 
        // Return the ID of the newly inserted message record (Will currently bring out a NullPointer warning - Ignore right now.)
    }

    public List<MessageRecord> findAll(String type) {
        if (type == null) 
        {
            return jdbc.query("SELECT * FROM messages ORDER BY recievedAt DESC LIMIT 200", ROW_MAPPER); // Query all messages if no type filter is provided
        }
        return jdbc.query("SELECT * FROM messages WHERE type = ? ORDER BY recievedAt DESC LIMIT 200", ROW_MAPPER, type); // Query messages filtered by type
    // public List<Message> findAll() {}
    }

    public Optional<MessageRecord> findById(String id) {
        return jdbc.query("SELECT * FROM message WHERE id = ?", ROW_MAPPER, id).stream().findFirst(); 
        // Query the message by ID and return the first result as an Optional
    }
    
    public Optional<MessageRecord> findRecent() {
        return jdbc.query("SELECT * FROM message ORDER BY recievedAt DESC LIMIT 1", ROW_MAPPER).stream().findFirst();
        // Query the latest message and return it as an Optional
    }

    // Additional methods may go here
    // ...

    // // Enum representing the different types of message
    // public enum MessageType {
    //     INVENTORY,
    //     ORDER,
    //     RETURNS,
    //     SUPPLIER,
    //     WAREHOUSE,
    //     UNKNOWN
    // }

}