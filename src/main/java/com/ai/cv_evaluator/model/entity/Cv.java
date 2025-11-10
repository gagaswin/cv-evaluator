package com.ai.cv_evaluator.model.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Entity
public class Cv {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "cv_path", nullable = false)
  private String cvPath;

  @Column(name = "status", nullable = false)
  private String status;

  @Column(name = "result")
  private String result;
}
