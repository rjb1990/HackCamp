package com.dematic.broker.repository;
// Repository for managing exception records in the database
// Provides methods to insert, query, and update exception records
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import com.dematic.broker.model.ExceptionRecord;
import com.dematic.broker.model.ExceptionStatus;

@Repository
public class ExceptionRepository 
{
    @NonNull // Indicates that the ROW_MAPPER field should never be null
    private static final RowMapper<ExceptionRecord> ROW_MAPPER = (rs, row) -> new ExceptionRecord(
            rs.getLong("id"), 
            rs.getString("message_id"), 
            rs.getString("reason"), // Map the result set columns to the ExceptionRecord constructor
            ExceptionStatus.valueOf(rs.getString("status")), 
            rs.getString("ai_suggestion"), // Map the status and AI suggestion columns
            rs.getString("corrected_payload"), 
            rs.getString("created_at"), 
            rs.getString("resolved_at")); // Map the corrected payload, creation, and resolution timestamps
    private final JdbcTemplate jdbc; // JDBC template for executing SQL queries and updates against the database

    public ExceptionRepository(JdbcTemplate jdbc) 
    {
        this.jdbc = jdbc; // Initialize the JDBC template with the provided instance
    }

    public long insert(String messageId, String reason, String createdAt) 
    {
        // Insert a new exception record with the given message ID, reason, and creation timestamp, defaulting status to 'OPEN'
        jdbc.update("INSERT INTO exceptions (message_id, reason, status, created_at) VALUES (?, ?, 'OPEN', ?)",
                messageId, reason, createdAt); // Execute the insert query with the provided parameters
        return jdbc.queryForObject("SELECT MAX(id) FROM exceptions WHERE message_id = ?", Long.class, messageId); 
        // Return the ID of the newly inserted exception record (Will currently bring out a NullPointer warning - Ignore right now.)
    }

    public List<ExceptionRecord> findAll(String status) 
    {
        if (status == null || status.isBlank()) 
        {
            return jdbc.query("SELECT * FROM exceptions ORDER BY created_at DESC LIMIT 200", ROW_MAPPER); // Query all exceptions if no status filter is provided
        }
        return jdbc.query("SELECT * FROM exceptions WHERE status = ? ORDER BY created_at DESC LIMIT 200", ROW_MAPPER, status); // Query exceptions filtered by status
    }

    public Optional<ExceptionRecord> findById(long id) 
    {
        return jdbc.query("SELECT * FROM exceptions WHERE id = ?", ROW_MAPPER, id).stream().findFirst(); 
        // Query the exception by ID and return the first result as an Optional
    }

    public boolean resolve(long id, ExceptionStatus status, String resolvedAt) 
    {
        return jdbc.update("UPDATE exceptions SET status = ?, resolved_at = ? WHERE id = ? AND status = 'OPEN'", 
        // Update the status and resolved_at timestamp for the exception if it is currently 'OPEN'
                status.name(), resolvedAt, id) == 1; 
                // Return true if exactly one row was updated, indicating success
    }

    public void setCorrectedPayload(long id, String payload) 
    {
        jdbc.update("UPDATE exceptions SET corrected_payload = ? WHERE id = ? AND status = 'OPEN'", payload, id); 
        // Update the corrected_payload for the exception if it is currently 'OPEN'
    }

    public void updateReason(long id, String reason) {
        jdbc.update("UPDATE exceptions SET reason = ? WHERE id = ? AND status = 'OPEN'", reason, id); 
        // Update the reason for the exception if it is currently 'OPEN'
    }

    // public void setAiSuggestion(long id, String suggestion) 
    // {
    //     jdbc.update("UPDATE exceptions SET aiSuggestion = ? WHERE id = ? AND status = 'OPEN'", suggestion, id);
    //     // Update the ai_suggestion for the exception if it is currently 'OPEN'
    // }

    public List<ReasonCount> reasonCounts() 
    {
        return jdbc.query("SELECT reason, COUNT(*) AS total FROM exceptions WHERE status = 'OPEN' GROUP BY reason ORDER BY total DESC LIMIT 6",
                (rs, row) -> new ReasonCount(rs.getString("reason"), rs.getLong("total")));
                // Return a list of the top 6 reasons for open exceptions along with their counts
    }

    public long countOpenByCategory(ReasonCategory category) 
    {
        // Count the number of open exceptions for the given reason category
        // Use a SQL query to count the open exceptions matching the specified reason category
        if (category == null) 
        {
            throw new IllegalArgumentException("Reason category must not be null");
        }
        return java.util.Objects.requireNonNull(jdbc.queryForObject("""
                SELECT COUNT(*) FROM exceptions
                WHERE status = 'OPEN' AND
                  CASE
                    WHEN reason LIKE 'Unknown message type:%' THEN 'UNKNOWN_TYPE'
                    WHEN reason LIKE 'Malformed JSON:%' THEN 'MALFORMED_JSON'
                    WHEN reason LIKE 'No enabled routing rule matches %' THEN 'NO_RULE'
                    WHEN reason LIKE 'Simulated delivery failed for destination %' THEN 'DELIVERY_FAILED'
                    WHEN reason = 'quantity must be a non-negative number' THEN 'INVALID_QUANTITY'
                    WHEN reason IN ('payload must be a JSON object', 'items must be an array') THEN 'INVALID_PAYLOAD'
                    WHEN reason LIKE '% is required' THEN 'REQUIRED_FIELD'
                    ELSE 'OTHER'
                  END = ?
                """, Long.class, category.name()));
    }
    // Enum representing the different categories of reasons for open exceptions
    // Each enum constant has a label describing the reason category
    // The label can be used for display purposes or for mapping reasons to categories
    public enum ReasonCategory 
    {
        REQUIRED_FIELD("Missing required field"),
        INVALID_QUANTITY("Invalid quantity"),
        INVALID_PAYLOAD("Invalid payload"),
        UNKNOWN_TYPE("Unknown message type"),
        MALFORMED_JSON("Malformed JSON"),
        NO_RULE("No matching rule"),
        DELIVERY_FAILED("Delivery failed"),
        OTHER("Other");

        private final String label; // Label describing the reason category

        ReasonCategory(String label) 
        {
            this.label = label; // Assign the label to the enum constant
        }

        public String label() 
        {
            return label; // Return the label describing the reason category
        }
    }

    public record ReasonCount(String reason, long total) 
    {
        // Record representing the count of exceptions for a specific reason
        // The 'reason' field stores the reason for the exception
        // The 'total' field stores the count of exceptions for that reason
    }
}