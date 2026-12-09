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
        return jdbc.query("SELECT * FROM routing_rules ORDER BY priority DESC, name",
                (rs, row) -> new RoutingRule(rs.getLong("id"), rs.getString("name"), rs.getString("message_type"),
                        rs.getString("destination"), rs.getInt("priority"), rs.getInt("enabled") == 1));
    }

    public Optional<RoutingRule> findEnabledByType(String type) 
    {
        return jdbc.query("SELECT * FROM routing_rules WHERE message_type = ? AND enabled = 1 ORDER BY priority DESC LIMIT 1",
                (rs, row) -> new RoutingRule(rs.getLong("id"), rs.getString("name"), rs.getString("message_type"),
                        rs.getString("destination"), rs.getInt("priority"), rs.getInt("enabled") == 1), type)
                .stream().findFirst();
    }

    public boolean update(long id, int priority, boolean enabled, String destination) {
        return jdbc.update("UPDATE routing_rules SET priority = ?, enabled = ?, destination = ? WHERE id = ?",
                priority, enabled ? 1 : 0, destination, id) == 1;
    }
}
