package com.dematic.broker.service;

import com.dematic.broker.model.RoutingRule;
import com.dematic.broker.repository.RuleRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RuleEngine {
    private final RuleRepository rules;