package com.dematic.broker.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.util.Set;

// Pretends to deliver messages to the destination systems.
// There are no real systems behind these, so delivery always works
// unless the destination is unknown or the feeder has faked an outage.
@Service
public class EndpointService 
{
    // The four destinations. MetricsConfig uses this list as well for the Grafana counters.
    public static final Set<String> DESTINATIONS = Set.of("Inventory", "Supplier", "Orders", "Warehouse");

    // Returns true if delivered, false if it failed.
    // If this returns false the broker records a "Simulated delivery failed" exception.
    public boolean deliver(String destination, JsonNode payload) 
    {
        // Can't deliver to a destination that doesn't exist
        // (could happen if someone mistypes a destination when editing a rule)
        if (destination == null || !DESTINATIONS.contains(destination))
        {
            return false;
        }

        // The feeder adds "_simulateEndpointFailure": true to some messages to fake the system being down.
        // path() gives an empty node instead of null when the field isn't there,
        // and asBoolean(false) treats a missing field as false.
        if (payload != null && payload.path("_simulateEndpointFailure").asBoolean(false))
        {
            return false;
        }

        return true;
    }
}