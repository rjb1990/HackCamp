package com.dematic.broker.model;
// Record representing a routing rule for messages, including its condition, destination, priority, and enabled status.
public record RoutingRule(
    long id,
    String name, 
    String messageType,
    String destination,
    int priority,
    boolean enabled) 
{
    // Record representing a routing rule for messages.
    // id: Unique identifier for the routing rule.
    // name: Name of the routing rule.
    // messageType: Type of message the rule applies to.
    // destination: Destination to route the message to.
    // priority: Priority of the routing rule.
    // enabled: Whether the routing rule is enabled.
}