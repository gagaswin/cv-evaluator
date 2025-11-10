package com.ai.cv_evaluator.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EStatus {
  UPLOAD_SUCCESS("upload success"),
  UPLOAD_FAILED("upload failed"),
  QUEUED("queued"),
  PROCESSING("processing"),
  COMPLETED("completed");

  private final String statusFile;
}
