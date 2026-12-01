
package exception;

import model.InferenceResult;
import model.Message;

public interface InferenceService {
    public InferenceResult analyse(Message message);
}