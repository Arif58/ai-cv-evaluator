package id.evaluate.application_screening.service;

import id.evaluate.application_screening.domain.dto.request.EvaluationRequest;
import id.evaluate.application_screening.domain.dto.response.JobStatusResponse;
import id.evaluate.application_screening.domain.entity.EvaluationJob;

public interface EvaluationService {

  EvaluationJob createJob(EvaluationRequest evaluationRequest);
  void processEvaluation(String jobId);
  JobStatusResponse getJob(String jobId);
}
