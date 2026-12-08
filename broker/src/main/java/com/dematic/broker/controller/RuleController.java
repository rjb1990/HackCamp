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
public class RuleController {

    // Fields
    private final RuleRepository rules;

    // Constructor
    public RuleController(RuleRepository rules) {
        this.rules = rules;
    }

    // Methods
    /**
     * Returns a list of all the routing rules.
     * 
     * @return List
     */
    @GetMapping
    public List<RoutingRule> list() {
        // Am I insane or is this all that is needed for this?
        // Probably needs some checks to make sure that the list
        // given is as we want it??? maybe?? idk
        return rules.findAll();
    }

    /**
     * Updates a rule in the routing table with new details.
     * Updating priority, enabled and destination.
     * 
     * @param id
     * @param update
     * @return Map
     */
    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable long id, @RequestBody RuleUpdate update) {
        // Update method returns true if udpate was successful,
        // false if was not successful

        // This could use a ResourceNotFoundException instead but idk
        Boolean check = rules.update(id, update.priority(), update.enabled(), update.destination());
        if (!check)
            return Map.of("updated", false);
        return Map.of("updated", true);
    }

    /**
     * Used by update to set new attributes of RoutingRule record.
     * 
     * @param priority
     * @param enabled
     * @param destination
     */
    public record RuleUpdate(int priority, boolean enabled, String destination) {
        // I have no idea if anything needs to go here
        // because records don't have setters and I don't
        // really know the purpose of this method honestly.
    }
}
