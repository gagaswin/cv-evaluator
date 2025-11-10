package com.ai.cv_evaluator.model.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Entity
public class PdfDocument {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "type", nullable = false)
  private String type;

  @Column(name = "path", nullable = false)
  private String path;

  @Column(name = "status", nullable = false)
  private String status;
}
