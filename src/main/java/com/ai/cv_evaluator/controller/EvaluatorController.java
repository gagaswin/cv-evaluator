package com.ai.cv_evaluator.controller;

import com.ai.cv_evaluator.model.dto.UploadResponseDto;
import com.ai.cv_evaluator.service.EvaluatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cv-evaluator")
public class EvaluatorController {
  private final EvaluatorService evaluatorService;

  @PostMapping("/upload")
  public ResponseEntity<UploadResponseDto> upload(@RequestParam("cv") MultipartFile cv,
                                                  @RequestParam("project_report") MultipartFile projectReport) {
    UploadResponseDto upload = evaluatorService.upload(cv, projectReport);
    return ResponseEntity.ok().body(upload);
  }

//  @PostMapping("/evaluate/")
//  public ResponseEntity<EvaluateResponseDto> evaluate() {
//    return ResponseEntity.ok();
//  }
//
//  @PostMapping("/result/{id}")
//  public ResponseEntity<ResultResponseDto> result() {
//    return ResponseEntity.ok();
//  }
}
