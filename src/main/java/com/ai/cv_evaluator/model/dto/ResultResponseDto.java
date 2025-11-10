package com.ai.cv_evaluator.model.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResultResponseDto {
  private Integer id;
  private String status;
  private ResultDto result;
}
