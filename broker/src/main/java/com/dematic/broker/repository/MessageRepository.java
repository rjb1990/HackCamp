
package com.dematic.broker.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.dematic.broker.DeprecatedAssets.Message;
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

    public Optional<Message> findById(UUID id) {

    }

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

    public long countByStatus(MessageStatus status) {
        
    }
}