package com.dematic.broker.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.dematic.broker.model.RoutingRule;
import com.dematic.broker.repository.RuleRepository;
import com.dematic.broker.service.EndpointService;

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
        // Checks if the boundary of priority is within range
        if (update.priority() < 0 || update.priority() > 1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Priority must be between 0 and 1000.");
        // Checks if the destination is real
        if (!EndpointService.DESTINATIONS.contains(update.destination()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Destination is not supported.");
        // Checks if the table actually gets updated
        if (!rules.update(id, update.priority(), update.enabled(), update.destination()))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Routing rule not found.");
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
        
    }
}
