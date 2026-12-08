package com.dematic.broker.repository;
// Repository for managing message records in the database.
import com.dematic.broker.model.MessageRecord;
import com.dematic.broker.model.MessageStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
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

    private final JdbcTemplate jdbc; // JdbcTemplate for executing SQL queries.

    public MessageRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc; // Initialize the JdbcTemplate
    }

    // public MessageRecord save(MessageRecord message) {}
  
    public long insert(String type, String payload, String recievedAt) {
        // Insert a new message record
        jdbc.update("INSERT INTO messages (type, payload, status, received_at) VALUES (?, ?, 'RECEIVED', ?)",
            type, payload, recievedAt
        ); // Execute the insert query with the provided parameters
        return jdbc.queryForObject("SELECT MAX(id) FROM messages WHERE payload = ?", Long.class, payload); 
        // Return the ID of the newly inserted message record (Will currently bring out a NullPointer warning - Ignore right now.)
    }

    // Method used by MessageBrokerService
    public long insert(String id, String type, String source, String payload, String recievedAt) {
        // Insert a new message record
        jdbc.update("INSERT INTO messages (id, type, source, payload, status, received_at) VALUES (?, ?, ?, ?, 'RECEIVED', ?)",
            id, type, source, payload, recievedAt
        ); // Execute the insert query with the provided parameters
        return jdbc.queryForObject("SELECT MAX(id) FROM messages WHERE payload = ?", Long.class, payload); 
        // Return the ID of the newly inserted message record (Will currently bring out a NullPointer warning - Ignore right now.)
    }

    public void updateProcessing(String id, MessageStatus status, String destination, String processedAt, long elapsedMS) 
    {
        // Update the processing details of a message record
        // Use jdbc.update to execute the SQL update query
        // Update the message record with the given ID, setting the new status, destination, processed timestamp, and elapsed processing time
    }

    public void updateRetryMetadata(String id, String type, String source)
    {
        // Update the retry metadata of a message record
        // Use jdbc.update to execute the SQL update query
        // Update the message record with the given ID, setting the new type and source values
    }

     public Optional<MessageRecord> findById(String id) 
    {
        return jdbc.query("SELECT * FROM messages WHERE id = ?", ROW_MAPPER, id).stream().findFirst(); 
        // Query the message by ID and return the first result as an Optional
    }

    public List<MessageRecord> findAll(String type) {
        if (type == null) 
        {
            return jdbc.query("SELECT * FROM messages ORDER BY recieved_at DESC LIMIT 200", ROW_MAPPER); // Query all messages if no type filter is provided
        }
        return jdbc.query("SELECT * FROM messages WHERE type = ? ORDER BY recieved_at DESC LIMIT 200", ROW_MAPPER, type); // Query messages filtered by type
    }

    public boolean exists(String id)
    {
        // Check if a message with the given ID exists
        // Return true if a message with the given ID exists, false otherwise
    }

    /*
    * Find all messages, optionally filtered by type
    * If type is null, return the latest 200 messages
    * Otherwise, return the latest 200 messages of the specified type
    */
    public List<MessageRecord> findRecent(String type, String status, int limit, int offset) 
    {
    /*
        Construct a SQL Query to fetch recent messages filtered by the type and status, utilising a 
        pagination limit and offset.
        we allow for a find all function above.
        The query should dynamically include the type and status filters only if they are provided.
    */ 
    }
    // public List<MessageRecord> findAll() {
    //     return jdbc.query("SELECT * FROM messages ORDER BY recievedAt DESC LIMIT 200", ROW_MAPPER);
    // }

   public long count()
   {
    // Count the total number of messages in the database (Use predicate)
   }
   public long countWhere(String predicate)
   {
       // Count the number of messages matching the given predicate this satisfies the condition specified by the predicate
   }
    
   public long countReceivedBetween(String start, String end) 
    { // Counts the number of messages received between the specified start and end timestamps.
        
    }

    public long countDeliveredBetween(String start, String end) 
    { // Counts the number of messages delivered between the specified start and end timestamps.
        
    }

    public long countDeliveredTo(String destination) 
    { // Counts the number of messages delivered to the specified destination.
        
    }

    public double averageProcessingTime() 
    { // Calculates the average processing time of messages that have a non-null processing time.
       
    }

    public List<DestinationCount> destinationCounts() 
    { // Retrieves a list of destinations along with the count of delivered messages for each destination.
       
    }
    public record DestinationCount(String destination, long total) 
    { // Represents a destination along with the count of delivered messages for that destination.
        // No additional fields or methods are needed as the record automatically provides accessors for its components.
    }
    public Optional<MessageRecord> findRecent() {
        return jdbc.query("SELECT * FROM message ORDER BY recieved_at DESC LIMIT 1", ROW_MAPPER).stream().findFirst();
        // Query the latest message and return it as an Optional
    }



}