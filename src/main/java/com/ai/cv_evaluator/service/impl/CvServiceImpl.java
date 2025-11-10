package com.ai.cv_evaluator.service.impl;

import com.ai.cv_evaluator.constant.EStatus;
import com.ai.cv_evaluator.model.dto.UploadResponseDto;
import com.ai.cv_evaluator.model.entity.Cv;
import com.ai.cv_evaluator.repository.CvRepository;
import com.ai.cv_evaluator.service.CvService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
public class CvServiceImpl implements CvService {
  private final CvRepository cvRepository;

  @Override
  public UploadResponseDto upload(MultipartFile file) {
    try {
      if (!"application/pdf".equals(file.getContentType())) {
        throw new RuntimeException();
      }

      String fileName = file.getOriginalFilename();
      byte[] bytes = file.getBytes();

      Path path = Paths.get("./data/file/" + fileName);
      Files.createDirectories(path.getParent());
      Files.write(path, bytes);

      Cv pdfFile = Cv.builder()
          .cvPath(path.toString())
          .status(EStatus.UPLOAD.getStatusFile())
          .build();

      Cv savedPdfFile = cvRepository.saveAndFlush(pdfFile);

      return UploadResponseDto.builder()
          .id(savedPdfFile.getId())
          .uploadStatus(savedPdfFile.getStatus())
          .build();

    } catch (IOException e) {
      throw new RuntimeException();
    }
  }
}
