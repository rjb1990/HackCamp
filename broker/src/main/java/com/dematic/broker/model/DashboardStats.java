package com.dematic.broker.model;
import java.util.Map;
import java.util.List;
// Model class representing dashboard statistics for message processing
// Contains total messages, delivered messages, exceptions, success rate, average processing time, breakdowns by destination and exception reasons, throughput points, recent messages, and feed status
public record DashboardStats( // Constructor with fields for dashboard statistics
    long total, 
    long delivered, 
    long exceptions, 
    double successRate, 
    double averageProcessingTimeMS, 
    Map<String, Long> byDestination,
    Map<String, Long> exceptionsByReasons,
    List<ThroughputPoint> throughput,
    List<MessageRecord> recentMessages,
    boolean feedRunning)
{
    public record ThroughputPoint(String bucket, long received, long delivered) // Constructor with fields for throughput points
    {
        // No additional validation or logic required for throughput points
    }
}
