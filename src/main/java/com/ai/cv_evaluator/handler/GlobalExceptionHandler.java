package com.ai.cv_evaluator.handler;

import com.ai.cv_evaluator.exception.EvaluatorException;
import com.ai.cv_evaluator.exception.ResourceNotFoundException;
import com.ai.cv_evaluator.model.dto.ErrorResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponseDto> handleResourceNotFound(ResourceNotFoundException e) {
    ErrorResponseDto error = new ErrorResponseDto();
    error.setErrorMessage(e.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(EvaluatorException.class)
  public ResponseEntity<ErrorResponseDto> handleEvaluator(EvaluatorException e) {
    ErrorResponseDto error = new ErrorResponseDto();
    error.setErrorMessage(e.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponseDto> handleGeneral(Exception e) {
    ErrorResponseDto error = new ErrorResponseDto();
    error.setErrorMessage(e.getMessage());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
  }
}
