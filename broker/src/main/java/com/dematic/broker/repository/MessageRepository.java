package com.dematic.broker.repository;
// Repository for managing message records in the database.
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.dematic.broker.model.MessageRecord;
import com.dematic.broker.model.MessageStatus;
// Provides methods for inserting, updating, and querying message records.
@Repository // Marks this class as a Spring repository component.
public class MessageRepository  // Repository for managing message records in the database.
{
    private static final RowMapper<MessageRecord> ROW_MAPPER = (rs, row) -> // Maps a ResultSet row to a MessageRecord object.
    {
        long processingTime = rs.getLong("processing_time_ms");
        Long processingTimeMs = rs.wasNull() ? null : processingTime;
        return new MessageRecord( // Constructs a new MessageRecord with the retrieved values.
                rs.getString("id"), rs.getString("message_type"), rs.getString("source"),
                rs.getString("payload"), MessageStatus.valueOf(rs.getString("status")),
                rs.getString("destination"), rs.getString("received_at"), rs.getString("processed_at"),
                processingTimeMs); // Returns the constructed MessageRecord.
    };

    private final JdbcTemplate jdbc; // JdbcTemplate for executing SQL queries and updates.

    public MessageRepository(JdbcTemplate jdbc) 
    {
        this.jdbc = jdbc; // Initializes the JdbcTemplate for this repository. & ensures it can be used for database operations.
    }

    public void insert(String id, String type, String source, String payload, String receivedAt) // Inserts a new message record into the database with the given details.
    {
        jdbc.update("INSERT INTO messages (id, message_type, source, payload, status, received_at) VALUES (?, ?, ?, ?, 'RECEIVED', ?)",
                id, type, source, payload, receivedAt);
    }

    public void updateProcessing(String id, MessageStatus status, String destination, String processedAt, long elapsedMs) // Updates the processing details of a message record, including status, destination, processed time, and elapsed processing time.
    {
        jdbc.update("UPDATE messages SET status = ?, destination = ?, processed_at = ?, processing_time_ms = ? WHERE id = ?",
                status.name(), destination, processedAt, elapsedMs, id);
    }

    public void updateRetryMetadata(String id, String type, String source) // Updates the retry metadata for a message record, specifically the message type and source.
    {
        jdbc.update("UPDATE messages SET message_type = ?, source = ? WHERE id = ?", type, source, id);
    }

    public Optional<MessageRecord> findById(String id) // Finds a message record by its ID, returning an Optional containing the record if found.
    {
        return jdbc.query("SELECT * FROM messages WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    public boolean exists(String id) 
    // Checks if a message record with the given ID exists in the database.
    {
        Boolean exists = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM messages WHERE id = ?)", Boolean.class, id);
        return Boolean.TRUE.equals(exists);
    }

    public List<MessageRecord> findRecent(String type, String status, int limit, int offset) // Retrieves a list of recent message records filtered by type and status, with pagination support.        
    {
        StringBuilder sql = new StringBuilder("SELECT * FROM messages WHERE 1=1");
        if (type != null && !type.isBlank()) sql.append(" AND message_type = ?");
                            if (status != null && !status.isBlank()) sql.append(" AND status = ?");
                            sql.append(" ORDER BY received_at DESC LIMIT ? OFFSET ?");
        if (type != null && !type.isBlank() && status != null && !status.isBlank()) {
            return jdbc.query(sql.toString(), ROW_MAPPER, type, status, limit, offset);
        }
        if (type != null && !type.isBlank()) return jdbc.query(sql.toString(), ROW_MAPPER, type, limit, offset);
        if (status != null && !status.isBlank()) return jdbc.query(sql.toString(), ROW_MAPPER, status, limit, offset);
        return jdbc.query(sql.toString(), ROW_MAPPER, limit, offset);
    }

    public long count() // Counts the total number of message records in the database.
    {
        return countWhere("");
    }

    public long countWhere(String predicate) // Counts the number of message records that satisfy the given SQL predicate.
    {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM messages " + predicate, Long.class);
        return count == null ? 0 : count;
    }

    public long countReceivedBetween(String start, String end) 
    { // Counts the number of messages received between the specified start and end timestamps.
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM messages WHERE received_at >= ? AND received_at < ?",
                Long.class, start, end);
        return count == null ? 0 : count;
    }

    public long countDeliveredBetween(String start, String end) 
    { // Counts the number of messages delivered between the specified start and end timestamps.
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM messages WHERE status = 'DELIVERED' AND processed_at >= ? AND processed_at < ?",
                Long.class, start, end);
        return count == null ? 0 : count;
    }

    public long countDeliveredTo(String destination) 
    { // Counts the number of messages delivered to the specified destination.
        return java.util.Objects.requireNonNull(jdbc.queryForObject(
                "SELECT COUNT(*) FROM messages WHERE status = 'DELIVERED' AND destination = ?", Long.class, destination));
    }

    public double averageProcessingTime() 
    { // Calculates the average processing time of messages that have a non-null processing time.
        Double average = jdbc.queryForObject("SELECT AVG(processing_time_ms) FROM messages WHERE processing_time_ms IS NOT NULL", Double.class);
        return average == null ? 0 : average;
    }

    public List<DestinationCount> destinationCounts() 
    { // Retrieves a list of destinations along with the count of delivered messages for each destination.
        return jdbc.query("SELECT destination, COUNT(*) AS total FROM messages WHERE status = 'DELIVERED' GROUP BY destination",
                (rs, row) -> new DestinationCount(rs.getString("destination"), rs.getLong("total")));
    }

    public record DestinationCount(String destination, long total) 
    { // Represents a destination along with the count of delivered messages for that destination.
        // No additional fields or methods are needed as the record automatically provides accessors for its components.
    }
}
