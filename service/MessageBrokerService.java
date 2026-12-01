package service;

import exception.ExceptionService;
import model.Message;
import repository.MessageRepository;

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