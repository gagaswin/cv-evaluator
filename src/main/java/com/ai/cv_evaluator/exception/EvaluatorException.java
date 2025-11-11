package com.ai.cv_evaluator.exception;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class EvaluatorException extends RuntimeException {
  public EvaluatorException(String message) {
    super(message);
  }

  public EvaluatorException(String message, Throwable cause) {
    super(message, cause);
  }
}
