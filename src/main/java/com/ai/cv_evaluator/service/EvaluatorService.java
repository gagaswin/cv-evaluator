package com.ai.cv_evaluator.service;

import com.ai.cv_evaluator.model.dto.EvaluateRequestDto;
import com.ai.cv_evaluator.model.dto.EvaluateResponseDto;
import com.ai.cv_evaluator.model.dto.ResultResponseDto;
import com.ai.cv_evaluator.model.dto.UploadResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface EvaluatorService {
  UploadResponseDto upload(MultipartFile cv, MultipartFile projectReport);

  EvaluateResponseDto evaluate(EvaluateRequestDto evaluateRequestDto, String apiKey);

  ResultResponseDto result(String id);
}
