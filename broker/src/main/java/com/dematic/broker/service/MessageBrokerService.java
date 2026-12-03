package com.dematic.broker.service;

import com.dematic.broker.exception.ExceptionService;
import com.dematic.broker.model.Message;
import com.dematic.broker.repository.MessageRepository;

public class MessageBrokerService {

    private ValidationService validService;
    private RuleEngine ruleEngine;
    private ExceptionService exceptionService;
    private MessageRepository messageRepository;

    public MessageBrokerService() {
        validService = new ValidationService();
        ruleEngine = new RuleEngine();
        exceptionService = new ExceptionService();
        // Here would be messageRepository in future
    }

    public void processMessage(Message message) {
        // For Thursday, this is going to be sending the message
        // to the MessageRepository
    }

    public void routeMessage(Message message) {
        
    }
}