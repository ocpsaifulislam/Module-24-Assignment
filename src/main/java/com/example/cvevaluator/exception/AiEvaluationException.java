package com.example.cvevaluator.exception;

public class AiEvaluationException extends RuntimeException {

    public AiEvaluationException(String message) {
        super(message);
    }

    public AiEvaluationException(String message, Throwable cause) {
        super(message, cause);
    }
}
