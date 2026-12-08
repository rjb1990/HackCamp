package com.dematic.broker.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.dematic.broker.model.DashboardStats;
import com.dematic.broker.model.MessageRecord;
import com.dematic.broker.repository.ExceptionRepository;
import com.dematic.broker.repository.MessageRepository;

@Service
public class StatsService {
    private final MessageRepository messages;
    private final ExceptionRepository exceptions;
    private final DataFeederService feeder;

    public StatsService(MessageRepository messages, ExceptionRepository exceptions, DataFeederService feeder) 
    {
        this.messages = messages;
        this.exceptions = exceptions;
        this.feeder = feeder;
    }

    public DashboardStats snapshot() 
    {
        long total = messages.count();
        long delivered = messages.countWhere("WHERE status = 'DELIVERED'");
        long exceptionCount = messages.countWhere("WHERE status = 'EXCEPTION'");
        double successRate = total == 0 ? 0 : delivered * 100.0 / total;
        Map<String, Long> byDestination = new LinkedHashMap<>();
        messages.destinationCounts().forEach(count -> byDestination.put(count.destination(), count.total()));
        Map<String, Long> byReason = new LinkedHashMap<>();
        exceptions.reasonCounts().forEach(count -> byReason.put(count.reason(), count.total()));

        List<DashboardStats.ThroughputPoint> throughput = new ArrayList<>();
        Instant now = Instant.now().truncatedTo(ChronoUnit.HOURS);
        for (int i = 11; i >= 0; i--) 
        {
            Instant start = now.minus(i, ChronoUnit.HOURS);
            Instant end = start.plus(1, ChronoUnit.HOURS);
            long received = messages.countReceivedBetween(start.toString(), end.toString());
            long sent = messages.countDeliveredBetween(start.toString(), end.toString());
            throughput.add(new DashboardStats.ThroughputPoint(start.toString(), received, sent));
        }

        List<MessageRecord> recent = messages.findRecent(null, null, 8, 0);
        return new DashboardStats(total, delivered, exceptionCount, successRate, messages.averageProcessingTime(),
                byDestination, byReason, throughput, recent, feeder.status().running());
    }
}
