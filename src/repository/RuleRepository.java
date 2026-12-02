
package repository;

import java.util.List;
import model.RoutingRule;

public interface RuleRepository {
    public List<RoutingRule> findAll();
}