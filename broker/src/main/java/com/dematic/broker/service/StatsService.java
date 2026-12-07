package com.dematic.broker.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.dematic.broker.model.DashboardStats;
import com.dematic.broker.model.MessageRecord;
import com.dematic.broker.repository.ExceptionRepository;
import com.dematic.broker.repository.MessageRepository;

@Service
public class StatsService {
    private final MessageRepository messages;
    private final ExceptionRepository exceptions;
    private final DataFeederService feeder;

    public StatsService(MessageRepository messages, ExceptionRepository exceptions, DataFeederService feeder) {
        this.messages = messages;
        this.exceptions = exceptions;
        this.feeder = feeder;
    }