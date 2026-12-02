
package com.dematic.broker.repository;

import java.util.List;

import com.dematic.broker.model.RoutingRule;

public interface RuleRepository {
    public List<RoutingRule> findAll();
}