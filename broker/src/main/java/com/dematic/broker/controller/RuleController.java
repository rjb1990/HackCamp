package com.dematic.broker.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dematic.broker.model.RoutingRule;
import com.dematic.broker.repository.RuleRepository;

@RestController
@RequestMapping("/api/rules")
public class RuleController 
{
    private final RuleRepository rules;

    public RuleController(RuleRepository rules) 
    {
        this.rules = rules;
    }

    @GetMapping
    public List<RoutingRule> list() 
    {
        return rules.findAll();
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable long id, @RequestBody RuleUpdate update) 
    {
        // if statements to validate the update fields can be added here
        // the actual update logic can be implemented here, for example:
        // rules.update(id, update.priority(), update.enabled(), update.destination());
        return Map.of("updated", true);
    }

    public record RuleUpdate(int priority, boolean enabled, String destination) 
    {
        
    }
}
