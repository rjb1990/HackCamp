package com.dematic.broker.config;
// Database configuration for SQLite and seeding default routing rules
// Sets up SQLite-specific settings and ensures default routing rules are present in the database
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Configuration class for setting up the SQLite database and seeding default routing rules
@Configuration // Configuration Annotation as required by SpringBoot
public class DatabaseConfig 
{
    @Bean // Bean for initializing SQLite settings and seeding default routing rules
    ApplicationRunner sqliteSettings(JdbcTemplate jdbcTemplate) // ApplicationRunner for SQLite settings and seeding rules
    {
        return args -> 
        { // Lambda for ApplicationRunner & Database Initialization
            if (jdbcTemplate.getDataSource() != null) // Check if the DataSource is available before proceeding with SQLite settings
                {
                try (var connection = jdbcTemplate.getDataSource().getConnection()) // Try-with-resources to obtain a connection and ensure it is closed properly
                {
                    if (!connection.getMetaData().getURL().startsWith("jdbc:sqlite:")) return; // Skip if the database is not SQLite
                }
                // Ensure the "data" directory exists for SQLite database file
                Files.createDirectories(Path.of("data"));
                jdbcTemplate.execute("PRAGMA journal_mode=WAL");
                jdbcTemplate.execute("PRAGMA foreign_keys=ON");
                jdbcTemplate.execute("PRAGMA busy_timeout=5000");
                }
                // Creation of Seed rule set as per requirements laid out in project plan
                List<SeedRule> defaults = List.of(
                    new SeedRule("Inventory updates", "INVENTORY_UPDATE", "Inventory"),
                    new SeedRule("Supplier updates", "SUPPLIER_UPDATE", "Supplier"),
                    new SeedRule("Purchase orders", "PURCHASE_ORDER", "Orders"),
                    new SeedRule("Stock movements", "STOCK_MOVEMENT", "Warehouse"));
                    // Insert each default rule into the database if it does not already exist
                    for (SeedRule rule : defaults) 
                {
                    // Check if the routing rule already exists in the database
                Integer count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM routing_rules WHERE message_type = ?", Integer.class, rule.messageType());
                if (count != null && count == 0) {
                    jdbcTemplate.update("INSERT INTO routing_rules (name, message_type, destination, priority, enabled) VALUES (?, ?, ?, 10, 1)",
                            rule.name(), rule.messageType(), rule.destination());
                }
            }
        };
    }
    // Record representing a seed routing rule with name, message type, and destination
    private record SeedRule(String name, String messageType, String destination) {
    }
}
