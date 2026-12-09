package com.dematic.broker.config;
// Provides the Jackson 2 ObjectMapper bean that services and controllers inject.
// Spring Boot 4 auto-configures only Jackson 3 (tools.jackson), so the
// com.fasterxml ObjectMapper used across this codebase must be declared explicitly.
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig
{
    @Bean // Shared ObjectMapper for JSON parsing and serialization across the application
    ObjectMapper objectMapper()
    {
        return new ObjectMapper();
    }
}
