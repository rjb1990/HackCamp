package com.dematic.broker.service;

import com.dematic.broker.model.InboundMessage;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import java.util.List;

// Checks incoming messages before they get routed.
// validate() returns null if the message is fine, or a reason if something is wrong.
// Don't change the wording of the reasons, ExceptionRepository uses them to group exceptions for Grafana.
@Service
public class ValidationService {

    // Message types the broker knows how to handle
    private static final List<String> TYPES = List.of(
            "INVENTORY_UPDATE", "SUPPLIER_UPDATE", "PURCHASE_ORDER", "STOCK_MOVEMENT");

    public String validate(InboundMessage message)
    {
        // Can't check anything without a message
        if (message == null)
        {
            return "message is required";
        }

        // Payload has to be a JSON object so we can read fields from it
        JsonNode payload = message.payload();
        if (payload == null || !payload.isObject())
        {
            return "payload must be a JSON object";
        }

        // Reject types we don't know about
        // (if the type was missing, the broker already set it to "UNKNOWN" so it fails here too)
        String type = message.type();
        if (!TYPES.contains(type))
        {
            return "Unknown message type: " + type;
        }

        // Each type needs different fields, required() does the actual checking
        return switch (type)
        {
            case "INVENTORY_UPDATE" -> required(payload, "sku", "quantity", "location");
            case "SUPPLIER_UPDATE"  -> required(payload, "supplierId", "supplierName");
            case "PURCHASE_ORDER"   -> purchaseOrder(payload);
            case "STOCK_MOVEMENT"   -> required(payload, "sku", "quantity", "fromLocation", "toLocation");
            // Shouldn't happen because of the TYPES check above, but the switch needs a default
            default                 -> "Unknown message type: " + type;
        };
    }

    // Purchase orders need the normal field check and items has to be a list
    private String purchaseOrder(JsonNode payload)
    {
        String problem = required(payload, "orderId", "supplierId", "items");
        if (problem != null)
        {
            return problem;
        }
        if (!payload.get("items").isArray())
        {
            return "items must be an array";
        }
        return null;
    }

    // Checks that every field passed in is present and not empty, and that quantity is valid if there is one
    private String required(JsonNode payload, String... fields)
    {
        for (String field : fields)
        {
            JsonNode value = payload.get(field);
            if (value == null || value.isNull() || (value.isTextual() && value.asText().isBlank())) 
            {
                return field + " is required";
            }
        }
        // Quantity can't be text or a negative number
        JsonNode quantity = payload.get("quantity");
        if (quantity != null && (!quantity.isNumber() || quantity.asDouble() < 0)) 
        {
            return "quantity must be a non-negative number";
        }
        return null;
    }
}