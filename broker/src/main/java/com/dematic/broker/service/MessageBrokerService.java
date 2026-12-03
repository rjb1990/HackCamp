package com.dematic.broker.service;

import org.springframework.stereotype.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import com.dematic.broker.exception.ExceptionService;
import com.dematic.broker.model.Message;
import com.dematic.broker.repository.MessageRepository;

@Service 
public class MessageBrokerService {

    private ValidationService validService;
    private RuleEngine ruleEngine;
    private ExceptionService exceptionService;
    private MessageRepository messageRepository;

    public List<Message> getMessages() {
        return messageRepository.findAll();
    }
    
    public void processMessage(Message message) {
        // messageRepository.save(message);
    }

    public void routeMessage(Message message) {
        
    }
}