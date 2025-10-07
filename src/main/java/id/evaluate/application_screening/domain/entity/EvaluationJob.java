package id.evaluate.application_screening.domain.entity;

import id.evaluate.application_screening.domain.dto.response.Result;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "evaluation_job")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationJob {

  @Id
  private String id;

  @Field(value = "job_title")
  private String jobTitle;

  @Field(value = "cv_file")
  private FileEntity cvFile;

  @Field(value = "report_file")
  private FileEntity reportFile;

  @Field(value = "status")
  private JobStatus status;

  private Result result;

  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
