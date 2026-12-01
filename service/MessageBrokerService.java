package service;

import repository.MessageRepository;
import exception.ExceptionService;

class MessageBrokerService {

    private ValidationService validService;
    private RuleEngine ruleEngine;
    private ExceptionService exceptionService;
    private MessageRepository messageRepository;



    public void processMessage(Message message) {

    }

    public void routeMessage(Message message) {
        
    }
}