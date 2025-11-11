package com.ai.cv_evaluator.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UploadResponseDto {
  @JsonProperty("cv_id")
  private Long cvId;

  @JsonProperty("project_report_id")
  private Long projectReportId;

  @JsonProperty("upload_status")
  private String uploadStatus;
}
