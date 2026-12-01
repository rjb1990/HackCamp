
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.ExceptionRecord;
import model.ExceptionStatus;
import model.RoutingRule;

interface ExceptionRepository {
    public ExceptionRecord save(ExceptionRecord record);
    public List<ExceptionRecord> findAll();
    public Optional<ExceptionRecord> findById(UUID id);
    public void updateStatus(UUID id, ExceptionStatus status);
}