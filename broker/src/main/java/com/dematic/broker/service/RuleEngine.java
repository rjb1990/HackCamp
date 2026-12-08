package com.dematic.broker.service;

import com.dematic.broker.model.RoutingRule;
import com.dematic.broker.repository.RuleRepository;
import org.springframework.stereotype.Service;
import java.util.Optional;

// Works out where a message should go.
// The rules are stored in the routing_rules table, so they can be changed without touching the code.
@Service
public class RuleEngine 
{
    private final RuleRepository rules;

    // Spring passes in the RuleRepository
    public RuleEngine(RuleRepository rules) 
    {
        this.rules = rules;
    }

    // Returns the enabled rule for this message type, or an empty Optional if there isn't one.
    // An empty result means the broker records a "No enabled routing rule matches" exception.
    // Called route() because that's the name MessageBrokerService uses.
    public Optional<RoutingRule> route(String type) 
    {
        // No point asking the database if there's no type
        if (type == null || type.isBlank())
        {
            return Optional.empty();
        }
        return rules.findEnabledByType(type);
    }
}