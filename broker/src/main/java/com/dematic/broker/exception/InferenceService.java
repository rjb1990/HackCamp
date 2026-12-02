
package com.dematic.broker.exception;

import com.dematic.broker.model.InferenceResult;
import com.dematic.broker.model.Message;

public interface InferenceService {
    public InferenceResult analyse(Message message);
}