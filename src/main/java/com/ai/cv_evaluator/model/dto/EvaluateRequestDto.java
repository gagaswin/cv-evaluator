package com.ai.cv_evaluator.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EvaluateRequestDto {
  @JsonProperty("job_title")
  private String jobTitle;

  @JsonProperty("cv_id")
  private Long cvId;

  @JsonProperty("report_id")
  private Long reportId;
}
