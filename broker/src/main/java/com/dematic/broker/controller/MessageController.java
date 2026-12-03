package com.dematic.broker.controller;

import java.util.List;
import java.util.UUID;
import com.dematic.broker.service.MessageBrokerService;
import com.dematic.broker.model.ExceptionRecord;
import com.dematic.broker.model.Message;


class MessageController {

    private MessageBrokerService brokerService;

    public MessageController() {
        brokerService = new MessageBrokerService();
    }

    public ResponseEntity receiveMessage(Message message) {
        
    }

    public List<ExceptionRecord> listExceptions() {

    }

    public void retryException(UUID id) {

    }

}