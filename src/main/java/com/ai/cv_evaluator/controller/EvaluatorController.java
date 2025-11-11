package com.ai.cv_evaluator.controller;

import com.ai.cv_evaluator.model.dto.EvaluateRequestDto;
import com.ai.cv_evaluator.model.dto.EvaluateResponseDto;
import com.ai.cv_evaluator.model.dto.ResultResponseDto;
import com.ai.cv_evaluator.model.dto.UploadResponseDto;
import com.ai.cv_evaluator.service.EvaluatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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

  @PostMapping("/evaluate")
  public ResponseEntity<EvaluateResponseDto> evaluate(@RequestBody EvaluateRequestDto evaluateRequestDto,
                                                      @RequestHeader("x-goog-api-key") String apiKey) {
    EvaluateResponseDto evaluate = evaluatorService.evaluate(evaluateRequestDto, apiKey);
    return ResponseEntity.ok().body(evaluate);
  }

  @GetMapping("/result/{id}")
  public ResponseEntity<ResultResponseDto> result(@PathVariable("id") String id) {
    ResultResponseDto result = evaluatorService.result(id);
    return ResponseEntity.ok().body(result);
  }
}
