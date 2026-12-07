package com.dematic.broker.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dematic.broker.DeprecatedAssets.Message;
import com.dematic.broker.exception.ExceptionService;
import com.dematic.broker.repository.MessageRepository;

@Service 
public class MessageBrokerService {

    private ValidationService validService;
    private RuleEngine ruleEngine;
    private ExceptionService exceptionService;
    private MessageRepository messageRepository;

    public MessageBrokerService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public List<Message> getMessages() {
        return messageRepository.findAll();
    }
    
    /**
     * What DataFeederService uses to send "made" Messages
     * out.
     * 
     * @param message
     */
    public void processMessage(Message message) {
        messageRepository.save(message);
    }

    public void routeMessage(Message message) {
        
    }
}