package id.evaluate.application_screening.domain.dto.response;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobStatusResponse {
  private String id;
  private String status;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private Result result;
}
