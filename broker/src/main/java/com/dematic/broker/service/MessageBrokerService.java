package com.dematic.broker.service;

import org.springframework.stereotype.Service;

import com.dematic.broker.exception.ExceptionService;
import com.dematic.broker.model.Message;
import com.dematic.broker.repository.MessageRepository;

@Service 
public class MessageBrokerService {

    private ValidationService validService;
    private RuleEngine ruleEngine;
    private ExceptionService exceptionService;
    private MessageRepository messageRepository;

    public void processMessage(Message message) {

    }

    public void routeMessage(Message message) {
        
    }
}