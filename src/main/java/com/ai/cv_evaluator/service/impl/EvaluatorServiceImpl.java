package com.ai.cv_evaluator.service.impl;

import com.ai.cv_evaluator.constant.EStatus;
import com.ai.cv_evaluator.constant.ETypeDocument;
import com.ai.cv_evaluator.model.dto.EvaluateRequestDto;
import com.ai.cv_evaluator.model.dto.EvaluateResponseDto;
import com.ai.cv_evaluator.model.dto.UploadResponseDto;
import com.ai.cv_evaluator.model.entity.PdfDocument;
import com.ai.cv_evaluator.repository.PdfDocumentRepository;
import com.ai.cv_evaluator.service.EvaluatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
public class EvaluatorServiceImpl implements EvaluatorService {
  private final PdfDocumentRepository documentRepository;

  @Override
  public UploadResponseDto upload(MultipartFile cv, MultipartFile projectReport) {
    try {
      if (!"application/pdf".equals(cv.getContentType()) && !"application/pdf".equals(projectReport.getContentType())) {
        throw new RuntimeException();
      }

      // CV
      String cvName = cv.getOriginalFilename();
      byte[] cvBytes = cv.getBytes();
      Path cvPath = Paths.get("./data/file/cv/" + cvName);
      Files.createDirectories(cvPath.getParent());
      Files.write(cvPath, cvBytes);

      PdfDocument cvFile = PdfDocument.builder()
          .type(ETypeDocument.CV.getFileType())
          .path(cvPath.toString())
          .status(EStatus.UPLOAD_SUCCESS.getStatusFile())
          .build();
      PdfDocument savedCvFile = documentRepository.saveAndFlush(cvFile);
      // ====

      // PROJECT REPORT
      String projectReportName = projectReport.getOriginalFilename();
      byte[] projectReportBytes = projectReport.getBytes();
      Path projectReportPath = Paths.get("./data/file/project-report/" + projectReportName);
      Files.createDirectories(projectReportPath.getParent());
      Files.write(projectReportPath, projectReportBytes);

      PdfDocument projectReportFile = PdfDocument.builder()
          .type(ETypeDocument.PROJECT_REPORT.getFileType())
          .path(projectReportPath.toString())
          .status(EStatus.UPLOAD_SUCCESS.getStatusFile())
          .build();
      PdfDocument savedProjectReportFile = documentRepository.saveAndFlush(projectReportFile);
      // ===

      String status;
      if (savedCvFile.getId() != null && savedProjectReportFile.getId() != null) {
        status = EStatus.UPLOAD_SUCCESS.getStatusFile();
      } else {
        status = EStatus.UPLOAD_FAILED.getStatusFile();
      }

      return UploadResponseDto.builder()
          .cvId(savedCvFile.getId())
          .projectReportId(savedProjectReportFile.getId())
          .uploadStatus(status)
          .build();

    } catch (IOException e) {
      throw new RuntimeException();
    }
  }

  @Override
  public EvaluateResponseDto evaluate(EvaluateRequestDto evaluateRequestDto) {
    return null;
  }
}
