package com.dematic.broker.service;
// Service for validating inbound messages
import com.dematic.broker.model.InboundMessage;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import java.util.List;

@Service // Marks this class as a Spring service component for dependency injection
public class ValidationService {
    private static final List<String> TYPES = List.of(
            "INVENTORY_UPDATE", "SUPPLIER_UPDATE", "PURCHASE_ORDER", "STOCK_MOVEMENT");

    public String validate(InboundMessage message) // Validates the given inbound message and returns an error message if invalid, otherwise null
    {
        // utilise if statements to create a validation engine here to process and validate the state of messages.
        // Check for required top-level fields
        
        
    }

    private String required(JsonNode payload, String... fields) // Checks for required fields in the payload and validates the quantity field if present
    {
        for (String field : fields) // Iterate over each required field and check if it is present and valid
        {
            JsonNode value = payload.get(field);
            if (value == null || value.isNull() || (value.isTextual() && value.asText().isBlank())) 
            {
                return field + " is required";
            }
            // Additional field-specific validations can be added here if needed
        }
        // Check for required quantity field
        JsonNode quantity = payload.get("quantity");
        if (quantity != null && (!quantity.isNumber() || quantity.asDouble() < 0)) 
        {
            return "quantity must be a non-negative number"; // Validate that the quantity field, if present, is a non-negative number
        }
        return null; // Return null if all required fields are present and valid
    }
}
