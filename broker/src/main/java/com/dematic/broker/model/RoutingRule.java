
package com.dematic.broker.model;

import java.util.UUID;

public class RoutingRule {
    private UUID id;
    private String condition;
    private String destination;
    private int priority;
    private boolean enabled;
}