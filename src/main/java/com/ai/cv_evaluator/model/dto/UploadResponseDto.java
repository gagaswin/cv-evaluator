package com.ai.cv_evaluator.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UploadResponseDto {
  private Integer id;

  @JsonProperty("upload_status")
  private String uploadStatus;
}
