package com.dematic.broker.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dematic.broker.model.DashboardStats;
import com.dematic.broker.service.StatsService;

@RestController
@RequestMapping("/api")
public class StatsController 
{
    // Fields
    private final StatsService stats;

    // Constructor
    public StatsController(StatsService stats) 
    {
        this.stats = stats;
    }

    // Methods
    /**
     * Generates the stats of the system.
     * 
     * @return DashboardStats
     */
    @GetMapping("/stats")
    public DashboardStats stats() 
    {
        // No clue if this needs anymore or not???
        return stats.snapshot();
    }
}
