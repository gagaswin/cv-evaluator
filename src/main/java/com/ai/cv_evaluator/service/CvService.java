package com.ai.cv_evaluator.service;

import com.ai.cv_evaluator.model.dto.UploadResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface CvService {
  UploadResponseDto upload(MultipartFile file);
}
