package com.dematic.broker.model;
// Record representing the configuration for a feeder, including operation interval and error simulation percentage.
public record FeederConfig(int intervalSeconds, int errorPercent) 
{
    // Interval in seconds between feeder operations.
    // Percentage of errors to simulate during feeder operations.
}
