package com.ai.cv_evaluator.service.impl;

import com.ai.cv_evaluator.constant.EStatus;
import com.ai.cv_evaluator.constant.ETypeDocument;
import com.ai.cv_evaluator.exception.EvaluatorException;
import com.ai.cv_evaluator.exception.ResourceNotFoundException;
import com.ai.cv_evaluator.model.dto.*;
import com.ai.cv_evaluator.model.entity.EvaluationJob;
import com.ai.cv_evaluator.model.entity.PdfDocument;
import com.ai.cv_evaluator.repository.EvaluationJobRepository;
import com.ai.cv_evaluator.repository.PdfDocumentRepository;
import com.ai.cv_evaluator.service.EvaluatorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class EvaluatorServiceImpl implements EvaluatorService {
  private final PdfDocumentRepository documentRepository;
  private final EvaluationJobRepository evaluationJobRepository;

  @Override
  public UploadResponseDto upload(MultipartFile cv, MultipartFile projectReport) {
    try {
      if (!"application/pdf".equals(cv.getContentType()) && !"application/pdf".equals(projectReport.getContentType())) {
        throw new EvaluatorException("non pdf file");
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
      throw new EvaluatorException("upload failed", e);
    }
  }

  @Override
  public EvaluateResponseDto evaluate(EvaluateRequestDto evaluateRequestDto, String apiKey) {
    EvaluationJob job = EvaluationJob.builder()
        .jobTitle(evaluateRequestDto.getJobTitle())
        .cvId(evaluateRequestDto.getCvId())
        .reportId(evaluateRequestDto.getReportId())
        .status("queued")
        .build();
    evaluationJobRepository.save(job);

    try {
      PdfDocument cv = documentRepository.findById(evaluateRequestDto.getCvId())
          .orElseThrow(() -> new ResourceNotFoundException("CV not found"));
      PdfDocument report = documentRepository.findById(evaluateRequestDto.getReportId())
          .orElseThrow(() -> new ResourceNotFoundException("Project report not found"));

      String cvText = extractPdfText(cv.getPath());
      String reportText = extractPdfText(report.getPath());

      String aiResult = callGeminiApi(evaluateRequestDto.getJobTitle(), cvText, reportText, apiKey);

      job.setStatus("completed");
      job.setResult(aiResult);
      evaluationJobRepository.save(job);
    } catch (Exception e) {
      job.setStatus("failed");
      evaluationJobRepository.save(job);
      throw new EvaluatorException("Evaluation failed", e);
    }

    return EvaluateResponseDto.builder()
        .id(job.getId())
        .status(job.getStatus())
        .build();
  }

  public ResultResponseDto result(String id) {
    EvaluationJob job = evaluationJobRepository.findById(Long.parseLong(id))
        .orElseThrow(() -> new RuntimeException("Job not found"));

    ResultDto resultDto = null;

    if (job.getResult() != null) {
      try {
        String raw = job.getResult();

        Pattern pattern = Pattern.compile("(?s)```json\\s*(\\{.*?\\})\\s*```");
        Matcher matcher = pattern.matcher(raw);
        String jsonPart;

        if (matcher.find()) {
          jsonPart = matcher.group(1);
        } else {
          jsonPart = raw.trim();
        }

//        jsonPart = jsonPart.replaceAll(",\\s*}", "}");

        ObjectMapper mapper = new ObjectMapper();
        resultDto = mapper.readValue(jsonPart, ResultDto.class);

      } catch (Exception e) {
        log.error("Failed to parse JSON: {}", job.getResult(), e);
        throw new EvaluatorException("Failed to parse job result JSON", e);
      }
    }

    return ResultResponseDto.builder()
        .id(job.getId())
        .status(job.getStatus())
        .result(resultDto)
        .build();
  }

  private String extractPdfText(String path) {
    try (PDDocument doc = PDDocument.load(new File(path))) {
      PDFTextStripper stripper = new PDFTextStripper();
      return stripper.getText(doc);
    } catch (IOException e) {
      throw new RuntimeException("Failed to extract PDF text", e);
    }
  }

  private String callGeminiApi(String jobTitle, String cvText, String reportText, String apiKey) {
    try {
      String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

      Map<String, Object> body = getPrompt(jobTitle, cvText, reportText);

      WebClient client = WebClient.builder()
          .defaultHeader("x-goog-api-key", apiKey)
          .build();

      String response = client.post()
          .uri(apiUrl)
          .bodyValue(body)
          .retrieve()
          .bodyToMono(String.class)
          .block();

      JSONObject json = new JSONObject(response);

      String text = json
          .getJSONArray("candidates")
          .getJSONObject(0)
          .getJSONObject("content")
          .getJSONArray("parts")
          .getJSONObject(0)
          .getString("text");

      return text
          .replaceAll("(?s)```json", "")
          .replaceAll("(?s)```", "")
          .replaceAll(",\\s*}", "}")
          .trim();
    } catch (Exception e) {
      throw new RuntimeException("Gemini API failed", e);
    }
  }

  private static Map<String, Object> getPrompt(String jobTitle, String cvText, String reportText) {
    String prompt = """
        Kamu adalah seorang evaluator HR.
        Berikan nilai pada kandidat berikut berdasarkan posisi pekerjaan: %s.
        Berikan hasil evaluasi dalam format JSON dengan kunci:
        - cv_match_rate (angka antara 0 dan 1),
        - cv_feedback (umpan balik singkat tentang CV),
        - project_score (nilai proyek antara 0 sampai 5),
        - project_feedback (umpan balik singkat tentang laporan proyek),
        - overall_summary (kesimpulan umum).
        
        Berikut datanya:
        
        CV:
        %s
        
        Laporan Proyek:
        %s
        """.formatted(jobTitle, cvText, reportText);

    return Map.of(
        "contents", List.of(Map.of(
            "role", "user",
            "parts", List.of(Map.of("text", prompt))
        ))
    );
  }
}
