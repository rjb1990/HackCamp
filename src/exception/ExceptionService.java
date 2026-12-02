
package exception;

import model.ExceptionRecord;
import model.InferenceResult;
import model.Message;
import repository.ExceptionRepository;

public class ExceptionService {
    private ExceptionRepository exceptionRepository;
    private InferenceService inferenceService;

    public ExceptionRecord handleException(Message message, String reason) {}
    public InferenceResult analyseWithAI(Message message) {}
}