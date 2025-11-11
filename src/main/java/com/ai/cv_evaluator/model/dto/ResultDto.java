package com.ai.cv_evaluator.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultDto {
  @JsonProperty("cv_match_rate")
  private Double cvMatchRate;

  @JsonProperty("cv_feedback")
  private String cvFeedback;

  @JsonProperty("project_score")
  private Double projectScore;

  @JsonProperty("project_feedback")
  private String projectFeedback;

  @JsonProperty("overall_summary")
  private String overallSummary;
}
