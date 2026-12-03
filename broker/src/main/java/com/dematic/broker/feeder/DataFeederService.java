package com.dematic.broker.feeder;

// Standard Java classes
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

// Spring classes: reading project files, running on a timer, registering a service
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

// Our own classes
import com.dematic.broker.model.Message;
import com.dematic.broker.service.MessageBrokerService;

// Jackson: the library that turns JSON text into Java objects
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Simulates the outside systems that would send messages to the broker.
 *
 * <p>How it works:
 * <ol>
 *   <li>When the app starts, it loads all the sample messages from data/messages.json.</li>
 *   <li>It waits until {@link #start()} is called.</li>
 *   <li>It then picks a random sample every few seconds and sends it to the broker.</li>
 *   <li>It carries on until {@link #stop()} is called.</li>
 * </ol>
 *
 * <p>Some samples are wrong on purpose (for example, a missing field or an unknown type),
 * so that the validation and exception handling can be tested too.
 *
 * <p>To add or change messages, edit messages.json and restart the app. This class does
 * not need to change.
 */
@Service // Tells Spring to create one DataFeederService and share it with classes that need it
public class DataFeederService {

    /**
     * One entry in messages.json, for example:
     * <pre>{ "type": "Order", "payload": { "orderId": "ORD-1001", "sku": "SKU-001", "quantity": 5 } }</pre>
     *
     * The names "type" and "payload" must match the names in the file. The payload is a
     * JsonNode, which can hold any JSON, because each message type has different fields.
     */
    private record Sample(String type, JsonNode payload) {}

    // Where the messages are sent. The broker validates and routes them.
    private final MessageBrokerService brokerService;

    // Every sample from messages.json, kept in memory so the file is only read once.
    private final Sample[] samples;

    // Whether the feeder is sending messages. It is off until start() is called.
    // "volatile" is needed because the timer and the dashboard run on different threads:
    // it makes sure the timer sees the change as soon as start() or stop() is called.
    private volatile boolean running = false;

    /**
     * Sets up the feeder and loads the dataset. Spring calls this once when the app starts.
     *
     * @param brokerService the broker that will receive the messages (supplied by Spring)
     * @param objectMapper  Jackson's JSON reader (supplied by Spring)
     * @throws IOException if messages.json is missing or cannot be read, which stops the app
     *                     from starting
     */
    public DataFeederService(MessageBrokerService brokerService, ObjectMapper objectMapper) throws IOException {
        this.brokerService = brokerService;

        // ClassPathResource looks inside src/main/resources.
        // Opening the file in the try (...) brackets closes it automatically afterwards.
        try (InputStream file = new ClassPathResource("data/messages.json").getInputStream()) {
            // Turn the JSON list into an array with one Sample per message
            this.samples = objectMapper.readValue(file, Sample[].class);
        }
    }

    /** Starts sending messages. Meant to be called by the dashboard's start button. */
    public void start() { running = true; }

    /** Stops sending messages. Meant to be called by the dashboard's stop button. */
    public void stop() { running = false; }

    /**
     * Sends one random message to the broker, but only if the feeder is running.
     *
     * <p>Spring calls this automatically on a timer, so our own code never needs to. The timer
     * never stops: while the feeder is off, this method is still called but does nothing.
     *
     * <p>The number of seconds between calls is feeder.interval-seconds in
     * application.properties. The timer also needs @EnableScheduling in BrokerApplication.
     */
    @Scheduled(fixedRateString = "${feeder.interval-seconds}", timeUnit = TimeUnit.SECONDS)
    public void sendNext() {
        if (running) {
            brokerService.processMessage(generateMessage());
        }
    }

    /**
     * Creates a new message from a randomly chosen sample. It does not send the message.
     *
     * <p>The same sample can be picked more than once, but each message gets its own id.
     *
     * @return a message that is ready to send to the broker
     */
    public Message generateMessage() {
        // nextInt(40) gives a number from 0 to 39, which matches the positions in an array of 40
        Sample sample = samples[ThreadLocalRandom.current().nextInt(samples.length)];

        // new Message() fills in a unique id, the RECEIVED status and the current time.
        // It also sets a placeholder type and payload, which we replace below.
        Message message = new Message();
        message.setType(sample.type());

        // Message stores its payload as text, so turn the JSON back into a String
        message.setPayload(sample.payload().toString());
        return message;
    }
}
