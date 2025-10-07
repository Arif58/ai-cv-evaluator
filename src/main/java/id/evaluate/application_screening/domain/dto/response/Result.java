package id.evaluate.application_screening.domain.dto.response;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
public class Result {
  @Field(value = "cv_match_rate")
  private double cvMatchRate;

  @Field(value = "cv_feedback")
  private String cvFeedback;

  @Field(value = "project_score")
  private double projectScore;

  @Field(value = "project_feedback")
  private String projectFeedback;

  @Field(value = "overall_summary")
  private String overallSummary;
}
