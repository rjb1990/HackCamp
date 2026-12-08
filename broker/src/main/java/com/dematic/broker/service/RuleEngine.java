package com.dematic.broker.service;

import com.dematic.broker.model.RoutingRule;
import com.dematic.broker.repository.RuleRepository;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class RuleEngine 
{
    private final RuleRepository rules;

    public RuleEngine(RuleRepository rules) 
    {
        this.rules = rules;
    }
    public Optional<RoutingRule> findEnabledRuleByType(String type) 
    {
        // use a return to allow for optional handling of the routing rule
    }
}