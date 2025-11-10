package com.ai.cv_evaluator.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationJob {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "job_title", nullable = false)
  private String jobTitle;

  @Column(name = "cv_id", nullable = false)
  private Integer cvId;

  @Column(name = "report_id", nullable = false)
  private Integer reportId;

  @Column(name = "status", nullable = false)
  private String status;

  @Lob
  @Column(name = "result")
  private String result;
}
