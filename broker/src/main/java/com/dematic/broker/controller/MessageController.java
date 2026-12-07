package com.dematic.broker.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.ModelAndView;

import com.dematic.broker.service.MessageBrokerService;
import com.dematic.broker.DeprecatedAssets.Message;
import com.dematic.broker.model.ExceptionRecord;
import com.dematic.broker.repository.MessageRepository;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;


@Controller 
class MessageController {

    private final MessageBrokerService brokerService;

    public MessageController(MessageBrokerService brokerService) {
        this.brokerService = brokerService;
    }

    @GetMapping("/messages")
    public String getMessages(Model model) {
        List<Message> list = brokerService.getMessages();
        model.addAttribute("messageList", list);
        return "index";
    }

    public ResponseEntity receiveMessage(Message message) {
        
    }

    public List<ExceptionRecord> listExceptions() {

    }

    public void retryException(UUID id) {

    }

}