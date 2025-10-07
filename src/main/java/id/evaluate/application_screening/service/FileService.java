package id.evaluate.application_screening.service;

import id.evaluate.application_screening.domain.entity.FileEntity;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {
  FileEntity uploadFile(MultipartFile file, String type);

}
