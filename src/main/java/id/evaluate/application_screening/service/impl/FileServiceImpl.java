package id.evaluate.application_screening.service.impl;

import id.evaluate.application_screening.domain.entity.FileEntity;
import id.evaluate.application_screening.repository.FileRepository;
import id.evaluate.application_screening.service.FileService;
import id.evaluate.application_screening.service.QdrantService;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

  private final FileRepository fileRepository;
  private final QdrantService qdrantService;

  @Override
  public FileEntity uploadFile(MultipartFile file, String type) {
    try {
      String uploadDir = "/Users/rivaldyarif/Downloads/Rakamin/application-screening/uploads/"+type+"/";
      File directory = new File(uploadDir);
      if (!directory.exists()) {
        directory.mkdirs(); // auto buat folder
      }

      // extension file
      String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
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
