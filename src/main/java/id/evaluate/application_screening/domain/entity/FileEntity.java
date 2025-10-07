package id.evaluate.application_screening.domain.entity;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "files")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileEntity {
  @Id
  private String id;

  @Field(value = "file_name")
  private String filename;

  @Field(value = "file_path")
  private String filepath;

  @Field(value = "type")
  private String type;

  @Field(value = "uploaded_at")
  private LocalDateTime uploadedAt;
}
