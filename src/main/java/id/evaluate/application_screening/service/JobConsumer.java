package id.evaluate.application_screening.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobConsumer {
  private final EvaluationService evaluationService;

  @KafkaListener(topics = "evaluation-jobs", groupId = "evaluator-group")
  public void consume(String jobId) {

    evaluationService.processEvaluation(jobId);
  }
}
