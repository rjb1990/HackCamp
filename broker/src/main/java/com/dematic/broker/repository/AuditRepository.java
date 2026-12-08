package com.dematic.broker.repository;

import com.dematic.broker.model.AuditRecord;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class AuditRepository {
    private static final RowMapper<AuditRecord> ROW_MAPPER = (rs, row) -> // Maps a ResultSet row to an AuditRecord object.
    {
        return new AuditRecord( // Constructs a new AuditRecord with the retrieved values.
                rs.getLong("id"), 
                rs.getString("message_id"), 
                rs.getString("action"), 
                rs.getString("details"), 
                rs.getString("created_at")
            ); // Returns the constructed AuditRecord.
    };
    private final JdbcTemplate jdbc;

    public AuditRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void record(String messageId, String action, String details, String createdAt) {
        // Insert a new record into the audit_log table
        jdbc.update("INSERT INTO audit_log (message_id, action, details, created_at) VALUES (?, ?, ?, ?)",
            messageId, action, details, createdAt
         ); // Execute the SQL insert statement using jdbc.update
        //  return jdbc.queryForObject("SELECT MAX(id) FROM audit_log WHERE created_at = ?", Long.class, createdAt); 
        //  // Return the ID
    }

    public List<AuditRecord> findForMessage(String messageId) 
    {
        // Query the audit_log table for records matching the given messageId, ordered by created_at,
        return jdbc.query("SELECT * FROM audit_log ORDER BY created_at DESC WHERE message_id = ?", ROW_MAPPER, messageId);
        // Return the list of AuditRecord objects for the given messageId
        // Use jdbc.query to execute the SQL query and map the result set to AuditRecord objects
    }
}
