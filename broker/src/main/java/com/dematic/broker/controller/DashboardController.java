package com.dematic.broker.controller;

import com.dematic.broker.service.MessageBrokerService;
import com.dematic.broker.feeder.DataFeederService;

public class DashboardController {

    // Fields
    private final MessageBrokerService brokerService;
    private final DataFeederService feederService;

    // Constructor
    public DashboardController(MessageBrokerService brokerService, DataFeederService feederService) {
        this.brokerService = brokerService;
        this.feederService = feederService;
    }

    // Methods

    public String index() {

    }

    public StatsDto getStatus() {

    }

    public void startFeeder() {

    }

    public void stopFeeder() {

    }

}