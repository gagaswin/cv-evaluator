package com.ai.cv_evaluator.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ETypeDocument {
  CV("CV"),
  PROJECT_REPORT("Project Report");

  private final String fileType;
}
