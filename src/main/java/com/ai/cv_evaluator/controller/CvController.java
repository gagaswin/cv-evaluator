package com.ai.cv_evaluator.controller;

import com.ai.cv_evaluator.model.dto.EvaluateResponseDto;
import com.ai.cv_evaluator.model.dto.ResultResponseDto;
import com.ai.cv_evaluator.model.dto.UploadResponseDto;
import com.ai.cv_evaluator.service.CvService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cv-evaluator")
public class CvController {
  private final CvService cvService;

  @PostMapping("/upload")
  public ResponseEntity<UploadResponseDto> upload(MultipartFile file) {
    UploadResponseDto upload = cvService.upload(file);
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
