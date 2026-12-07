
package com.dematic.broker.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.dematic.broker.DeprecatedAssets.Message;
import com.dematic.broker.model.MessageStatus;

@Repository
public class MessageRepository {

    public Message save(Message message) {

    }

    public Optional<Message> findById(UUID id) {

    }

    public List<Message> findAll() {
        Message msg_1 = new Message();
        Message msg_2 = new Message();
        List<Message> list = new ArrayList<Message>();
        list.add(msg_1);
        list.add(msg_2);
        return list;
    }

    public long countByStatus(MessageStatus status) {
        
    }
}