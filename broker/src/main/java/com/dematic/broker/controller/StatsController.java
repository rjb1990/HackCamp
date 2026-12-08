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
    private final StatsService stats;

    public StatsController(StatsService stats) 
    {
        this.stats = stats;
    }

    @GetMapping("/stats")
    public DashboardStats stats() 
    {
        return stats.snapshot();
    }
}
