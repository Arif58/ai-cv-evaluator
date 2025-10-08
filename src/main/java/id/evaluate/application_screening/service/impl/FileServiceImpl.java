package id.evaluate.application_screening.service.impl;

import id.evaluate.application_screening.domain.entity.FileEntity;
import id.evaluate.application_screening.repository.FileRepository;
import id.evaluate.application_screening.service.FileService;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

  private final FileRepository fileRepository;

  @Override
  public FileEntity uploadFile(MultipartFile file, String type) {
    try {
      String extension = Objects.requireNonNull(file.getOriginalFilename())
          .substring(file.getOriginalFilename().lastIndexOf("."));

      if (!extension.equals(".pdf")) {
        throw new RuntimeException("Invalid file type. Only PDF files are allowed.");
      }

      String uploadDir = "/Users/rivaldyarif/Downloads/Rakamin/application-screening/uploads/"+type+"/";
      File directory = new File(uploadDir);

      // extension file
      String uniqueName = file.getOriginalFilename() + "_" + System.currentTimeMillis()+extension;
      File dest = new File(directory, uniqueName);
      file.transferTo(dest);

      FileEntity entity = FileEntity.builder()
          .filename(uniqueName)
          .filepath(dest.getAbsolutePath())
          .type(type)
          .uploadedAt(LocalDateTime.now())
          .build();

      return fileRepository.save(entity);
    } catch (IOException e) {
      throw new RuntimeException("Failed to upload file", e);
    }
  }
}
