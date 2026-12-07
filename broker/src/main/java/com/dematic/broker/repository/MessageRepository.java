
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

    }

    public long countByStatus(MessageStatus status) {
        
    }
}