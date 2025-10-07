package id.evaluate.application_screening.controller;

import id.evaluate.application_screening.domain.dto.request.EvaluationRequest;
import id.evaluate.application_screening.domain.dto.response.JobStatusResponse;
import id.evaluate.application_screening.domain.entity.EvaluationJob;
import id.evaluate.application_screening.service.EvaluationService;
import id.evaluate.application_screening.service.JobProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EvaluationController {
  private final EvaluationService evaluationService;
  private final JobProducer jobProducer;

  @Value("${kafka.topic}")
  private String topic;

  @PostMapping("/evaluate")
  public JobStatusResponse evaluate(@RequestBody EvaluationRequest request) {
    EvaluationJob job = evaluationService.createJob(request);

    return JobStatusResponse.builder()
        .id(job.getId())
        .status(job.getStatus().name())
        .build();
  }

  @GetMapping("/result/{id}")
  public JobStatusResponse getResult(@PathVariable String id) {
    return evaluationService.getJob(id);
  }

  @PostMapping("/evaluate/{id}")
  public void processEvaluate(@PathVariable String id) {
    evaluationService.processEvaluation(id);
  }
}
