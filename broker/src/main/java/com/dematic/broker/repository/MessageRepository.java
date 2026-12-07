
package com.dematic.broker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import com.dematic.broker.model.MessageRecord;
import com.dematic.broker.model.MessageStatus;

/**
 * 
 * MessageRepository
 * 
 * The problem with this right now is that I'm not sure if
 * I need to make a Jdbc template that we use for the
 * queries of the databases.
 * 
 * If I am to use a jdbc template then that would have to
 * set up in the appConfig file, as well as application.properties.
 * 
 * But looking at how DatabaseController works, connects to
 * the Messages table without having this template.
 * 
 * I'm gonna assume that I need a jdbc template but then why
 * doesn't DatabaseController use it (I guess it exists before
 * a jdbc template is made???)
 */

@Repository
public class MessageRepository {

    /**
     * Inserts into Message table a Message
     * 
     * @param message
     * @return Message
     */
    public Message save(Message message) {
        // This is going to be SQL query that inserts into
        // Messages table the param message
    }
  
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
    public List<Message> findAll() {
        // This is going to be SQL query that selects
        // all from Messages table

        // Message msg_1 = new Message();
        // Message msg_2 = new Message();
        // List<Message> list = new ArrayList<Message>();
        // list.add(msg_1);
        // list.add(msg_2);
        // return list;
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