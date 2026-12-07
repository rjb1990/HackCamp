package com.dematic.broker.config;
// Metrics configuration for the broker using Micrometer to track message and exception statistics
import com.dematic.broker.repository.ExceptionRepository;
import com.dematic.broker.repository.MessageRepository;
import com.dematic.broker.service.EndpointService;
import io.micrometer.core.instrument.FunctionCounter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration // Configuration class for setting up broker metrics with Micrometer
public class MetricsConfig { 
    @Bean // Bean for setting up broker metrics with Micrometer
    MeterBinder brokerMetrics(MessageRepository messages, ExceptionRepository exceptions) 
    {
        return registry -> 
        { // Lambda for registering broker metrics with the provided registry
            FunctionCounter.builder("broker.messages.received", messages, MessageRepository::count) // FunctionCounter for tracking received messages
                    .description("Messages received and persisted by the broker")
                    .register(registry); // Register the received messages counter with the registry
            FunctionCounter.builder("broker.messages.delivered", messages, 
                            repository -> repository.countWhere("WHERE status = 'DELIVERED'")) // FunctionCounter for tracking delivered messages
                    .description("Messages successfully delivered by the broker")
                    .register(registry);
            for (String destination : EndpointService.DESTINATIONS) 
            {
                FunctionCounter.builder("broker.messages.delivered.by.destination", messages,
                                repository -> repository.countDeliveredTo(destination))
                        .description("Messages successfully delivered to each destination")
                        .tag("destination", destination)
                        .register(registry);
            }
            for (ExceptionRepository.ReasonCategory category : ExceptionRepository.ReasonCategory.values()) 
            {
                Gauge.builder("broker.exceptions.open", exceptions,
                                repository -> repository.countOpenByCategory(category))
                        .description("Open exceptions grouped by reason")
                        .tag("reason", category.label())
                        .register(registry);
            }
        };
    }
}
