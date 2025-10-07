package id.evaluate.application_screening.controller;

import id.evaluate.application_screening.domain.dto.response.UploadResponse;
import id.evaluate.application_screening.domain.entity.FileEntity;
import id.evaluate.application_screening.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/upload")
public class UploadController {
  private final FileService fileService;

  @PostMapping
  public UploadResponse upload(@RequestParam MultipartFile cv, @RequestParam MultipartFile report) {
    FileEntity cvFile = fileService.uploadFile(cv, "cv");
    FileEntity reportFile = fileService.uploadFile(report, "report");

    return UploadResponse.builder()
        .cvId(cvFile.getId())
        .reportId(reportFile.getId())
        .build();
  }

}
