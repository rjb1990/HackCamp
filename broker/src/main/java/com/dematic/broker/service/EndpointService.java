package com.dematic.broker.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class EndpointService 
{
    public static final Set<String> DESTINATIONS = Set.of("Inventory", "Supplier", "Orders", "Warehouse");

    public boolean deliver(String destination, JsonNode payload) 
    {
        // if the destination is not valid, return false
    }
}
