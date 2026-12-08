package com.dematic.broker.service;

// Service responsible for generating and feeding synthetic warehouse messages into the message broker
// import functions required to allow for communication with the message broker and JSON processing
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.dematic.broker.model.FeederConfig;
import com.dematic.broker.model.InboundMessage;
import com.dematic.broker.model.ProcessingResult;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

@Service // Marks this class as a Spring service component for dependency injection
public class DataFeederService 
{ // Service responsible for generating and feeding synthetic warehouse messages into the message broker
    private static final Logger logger = LoggerFactory.getLogger(DataFeederService.class);
    private static final List<String> PRODUCTS = List.of("Industrial Sensor", "Conveyor Belt", "Drive Motor", "Safety Scanner");
    private static final List<String> SUPPLIERS = List.of("Northstar Components", "Apex Industrial", "Harbor Supply");
    private static final List<String> LOCATIONS = List.of("ZONE-A", "ZONE-B", "ZONE-C", "DOCK-04");
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "warehouse-message-feeder");
        thread.setDaemon(true);
        return thread;
    });
    // Dependencies and configuration for the data feeder service
    // Message broker service for sending messages and object mapper for JSON processing
    private final MessageBrokerService broker;
    private final ObjectMapper objectMapper;
    private final AtomicLong generated = new AtomicLong();
    private final AtomicLong delivered = new AtomicLong();
    private final AtomicLong exceptions = new AtomicLong();
    private ScheduledFuture<?> scheduledTask;
    private int intervalSeconds = 2;
    private int errorPercent = 10;

    // Constructor for initializing the data feeder service with required dependencies
    public DataFeederService(MessageBrokerService broker, ObjectMapper objectMapper) 
    {
        this.broker = broker;
        this.objectMapper = objectMapper;
    }
    // Starts the scheduled task for generating warehouse messages at fixed intervals
    public synchronized void start() 
    {
        if (scheduledTask != null && !scheduledTask.isDone()) return;
        scheduledTask = scheduler.scheduleAtFixedRate(this::scheduledGenerate, 0, intervalSeconds,
                java.util.concurrent.TimeUnit.SECONDS);
    }
    // Stops the scheduled task for generating warehouse messages
    public synchronized void stop() 
    {
        if (scheduledTask != null) 
        {
            scheduledTask.cancel(false);
            scheduledTask = null;
        }
    }
    // Generates a single warehouse message, optionally injecting an error based on the error rate
    public ProcessingResult generateOne() 
    {
        boolean inject = ThreadLocalRandom.current().nextInt(100) < errorPercent;
        return processGenerated(inject ? randomError() : randomMessage());
    }

    // Generates a batch of warehouse messages with the specified count
    public List<ProcessingResult> generateBatch(int count) 
    {
        if (count < 1 || count > 50) throw new IllegalArgumentException("Batch size must be between 1 and 50");
        return java.util.stream.IntStream.range(0, count).mapToObj(index -> generateOne()).toList();
    }

    // Injects a synthetic error of the specified kind into the message stream
    public ProcessingResult injectError(String kind) 
    {
        String error = kind == null || kind.isBlank() ? "INVALID_QUANTITY" : kind.toUpperCase();
        if ("MALFORMED_JSON".equals(error)) 
        {
            generated.incrementAndGet();
            exceptions.incrementAndGet();
            return broker.processMalformed("{\"type\":", "synthetic malformed JSON scenario");
        }
        return processGenerated(errorMessage(error));
    }

    // Configures the data feeder service with the specified interval and error rate
    public synchronized FeederConfig configure(int interval, int errorRate) 
    {
        if (interval < 1 || interval > 60) throw new IllegalArgumentException("Interval must be between 1 and 60 seconds");
        if (errorRate < 0 || errorRate > 100) throw new IllegalArgumentException("Error percentage must be between 0 and 100");
        boolean restart = isRunning();
        intervalSeconds = interval;
        errorPercent = errorRate;
        if (restart) 
        {
            stop();
            start();
        }
        return new FeederConfig(intervalSeconds, errorPercent);
    }

    // Retrieves the current status of the data feeder service
    public synchronized FeederStatus status() 
    {
        return new FeederStatus(isRunning(), intervalSeconds, errorPercent,
                generated.get(), delivered.get(), exceptions.get());
    }

    // Checks if the data feeder service is currently running
    private synchronized boolean isRunning() 
    {
        return scheduledTask != null && !scheduledTask.isCancelled() && !scheduledTask.isDone();
    }

    // Scheduled task that generates a warehouse message at each tick
    private void scheduledGenerate() 
    {
        try 
        {
            generateOne();
        } 
        catch (RuntimeException exception) 
        {
            logger.error("Scheduled feeder tick failed; future ticks will continue", exception);
            exceptions.incrementAndGet();
        }
    }
    // Processes a generated warehouse message and updates the delivery and exception counters
    private ProcessingResult processGenerated(InboundMessage message) 
    {
        generated.incrementAndGet();
        ProcessingResult result = broker.process(message);
        if (result.messageStatus().name().equals("DELIVERED")) delivered.incrementAndGet();
        else exceptions.incrementAndGet();
        return result;
    }

    // Generates a random warehouse message with various types and payloads
    // The message type is chosen randomly among INVENTORY_UPDATE, SUPPLIER_UPDATE, PURCHASE_ORDER, and STOCK_MOVEMENT
    // The payload structure varies depending on the message type
    private InboundMessage randomMessage() 
    {
        int choice = ThreadLocalRandom.current().nextInt(4);
        String id = "generated-" + UUID.randomUUID();
        String source = "WAREHOUSE_" + ThreadLocalRandom.current().nextInt(1, 5);
        JsonNode payload;
        String type;
        switch (choice) 
        {
            case 0 -> 
            {
                type = "INVENTORY_UPDATE"; // Inventory update message
                payload = objectMapper.valueToTree(java.util.Map.of(
                        "sku", "SKU-" + ThreadLocalRandom.current().nextInt(1000, 9999),
                        "productName", pick(PRODUCTS),
                        "quantity", ThreadLocalRandom.current().nextInt(1, 501),
                        "location", pick(LOCATIONS)));
            }
            case 1 -> 
            {
                type = "SUPPLIER_UPDATE"; // Supplier update message
                payload = objectMapper.valueToTree(java.util.Map.of(
                        "supplierId", "SUP-" + ThreadLocalRandom.current().nextInt(100, 999),
                        "supplierName", pick(SUPPLIERS),
                        "sourceWarehouse", source));
            }
            case 2 -> 
            {
                type = "PURCHASE_ORDER"; // Purchase order message
                payload = objectMapper.valueToTree(java.util.Map.of(
                        "orderId", "PO-" + ThreadLocalRandom.current().nextInt(10000, 99999),
                        "supplierId", "SUP-" + ThreadLocalRandom.current().nextInt(100, 999),
                        "items", List.of(java.util.Map.of("sku", "SKU-" + ThreadLocalRandom.current().nextInt(1000, 9999),
                                "quantity", ThreadLocalRandom.current().nextInt(1, 100)))));
            }
            default -> 
            {
                type = "STOCK_MOVEMENT"; // Stock movement message
                String from = pick(LOCATIONS);
                String to = pick(LOCATIONS);
                payload = objectMapper.valueToTree(java.util.Map.of(
                        "sku", "SKU-" + ThreadLocalRandom.current().nextInt(1000, 9999),
                        "quantity", ThreadLocalRandom.current().nextInt(1, 101),
                        "fromLocation", from,
                        "toLocation", to));
            }
        }
        // Simulate endpoint failure with a 3% probability
        if (ThreadLocalRandom.current().nextInt(100) < 3) 
        {
            ((com.fasterxml.jackson.databind.node.ObjectNode) payload).put("_simulateEndpointFailure", true);
        }
        return new InboundMessage(id, type, source, Instant.now().toString(), payload);
    }
    // Generates a random error message based on predefined error scenarios
    private InboundMessage randomError() 
    {
        String[] errors = {"MISSING_FIELD", "UNKNOWN_TYPE", "INVALID_QUANTITY", "MISSING_SKU", "ENDPOINT_FAILURE"};
        return errorMessage(errors[ThreadLocalRandom.current().nextInt(errors.length)]);
    }

    // Generates an error message of the specified kind based on a valid random message
    // Supported kinds: MISSING_FIELD, UNKNOWN_TYPE, INVALID_QUANTITY, MISSING_SKU, ENDPOINT_FAILURE
    private InboundMessage errorMessage(String kind) 
    {
        InboundMessage valid = randomMessage();
        var payload = valid.payload().deepCopy();
        String type = valid.type();
        switch (kind) 
        {
            // Handle different error scenarios based on the kind of error specified
            case "MISSING_FIELD" -> payload = objectMapper.createObjectNode();
            case "UNKNOWN_TYPE" -> type = "UNKNOWN_WAREHOUSE_EVENT";
            case "INVALID_QUANTITY", "MISSING_SKU" -> { }
            case "ENDPOINT_FAILURE" -> { }
            default -> throw new IllegalArgumentException("Unsupported error scenario: " + kind);
        }
        if ("INVALID_QUANTITY".equals(kind)) 
        {
            // Set quantity to an invalid value (-1) for inventory-related messages
            if (type.equals("INVENTORY_UPDATE") || type.equals("STOCK_MOVEMENT")) {
                ((com.fasterxml.jackson.databind.node.ObjectNode) payload).put("quantity", -1);
            } 
            else 
                // If the message type is not inventory-related, create a new inventory update with invalid quantity
                {
                type = "INVENTORY_UPDATE";
                payload = objectMapper.createObjectNode().put("sku", "SKU-1001").put("location", "ZONE-A").put("quantity", -1);
            }
        } 
        // Handle missing SKU scenario
        else if ("MISSING_SKU".equals(kind)) 
        { 
        // Missing SKU scenario
            type = "INVENTORY_UPDATE";
            payload = objectMapper.createObjectNode().put("quantity", 10).put("location", "ZONE-A");
        } 
        else if ("ENDPOINT_FAILURE".equals(kind))
        // Handle endpoint failure scenario
        {
            type = "INVENTORY_UPDATE";
            payload = objectMapper.createObjectNode().put("sku", "SKU-1001").put("location", "ZONE-A")
                    .put("quantity", 10).put("_simulateEndpointFailure", true);
        // Simulate endpoint failure by adding a special flag to the payload
        }
        return new InboundMessage(valid.messageId(), type, valid.source(), valid.timestamp(), payload);
    }

    private String pick(List<String> values) // Pick a random value from the list
    {
        return values.get(ThreadLocalRandom.current().nextInt(values.size()));
    }

    @PreDestroy
    public void shutdown() // Shutdown the data feeder service and stop the scheduler
    {
        stop();
        scheduler.shutdownNow();
    }

    public record FeederStatus(boolean running, int intervalSeconds, int errorPercent,
                               long generated, long delivered, long exceptions) 
    {} // FeederStatus record representing the status of the data feeder service
}