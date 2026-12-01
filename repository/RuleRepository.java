
import java.util.List;
import model.RoutingRule;

interface RuleRepository {
    public List<RoutingRule> findAll();
}