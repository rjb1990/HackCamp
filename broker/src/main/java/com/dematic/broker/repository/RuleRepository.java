package com.dematic.broker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.dematic.broker.model.RoutingRule;

@Repository
public class RuleRepository 
{
    private static final RowMapper<RoutingRule> ROW_MAPPER = (rs, row) -> // Maps a ResultSet row to a RoutingRule object.
    {
        return new RoutingRule( // Constructs a new RoutingRule with the retrieved values.
                rs.getLong("id"), 
                rs.getString("name"), 
                rs.getString("message_type"), 
                rs.getString("destination"), 
                rs.getInt("priority"),
                rs.getBoolean("enabled")
            ); // Returns the constructed RoutingRule.
    };
    private final JdbcTemplate jdbc;
    public RuleRepository(JdbcTemplate jdbc) 
    {
        this.jdbc = jdbc;
    }

    public List<RoutingRule> findAll() 
    {
        // Query all routing rules ordered by priority and name
        // Use jdbc.query to execute the SQL query and map the result set to RoutingRule objects
        // Return the list of RoutingRule objects for all routing rules
        return jdbc.query("SELECT * FROM routing_rules ORDER BY priority DESC, name", ROW_MAPPER);
    }

    public Optional<RoutingRule> findEnabledByType(String type) 
    {
        // Query the routing_rules table for the enabled rule matching the given message type, ordered by priority
        // Use jdbc.query to execute the SQL query and map the result set to RoutingRule objects
        // Return the first RoutingRule object as an Optional
        return jdbc.query("SELECT * FROM routing_rules ORDER BY priority DESC WHERE enabled = 1 AND type = ?", ROW_MAPPER, type).stream().findFirst();
    }

    public boolean update(long id, int priority, boolean enabled, String destination) 
    {
        // Update the routing rule with the given ID, setting the new priority, enabled status, and destination
        // Use jdbc.update to execute the SQL update query
        // Return true if exactly one row was updated, false otherwise
    }
}
