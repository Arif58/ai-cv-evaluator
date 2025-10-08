package id.evaluate.application_screening.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.evaluate.application_screening.domain.dto.request.EvaluationRequest;
import id.evaluate.application_screening.domain.dto.response.JobStatusResponse;
import id.evaluate.application_screening.domain.dto.response.Result;
import id.evaluate.application_screening.domain.entity.EvaluationJob;
import id.evaluate.application_screening.domain.entity.FileEntity;
import id.evaluate.application_screening.domain.entity.JobStatus;
import id.evaluate.application_screening.repository.EvaluationJobRepository;
import id.evaluate.application_screening.repository.FileRepository;
import id.evaluate.application_screening.service.EvaluationService;
import id.evaluate.application_screening.service.GeminiService;
import id.evaluate.application_screening.service.QdrantService;
import id.evaluate.application_screening.utils.PdfUtils;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements EvaluationService {

  private final EvaluationJobRepository evaluationJobRepository;
  private final FileRepository fileRepository;
  private final GeminiService geminiService;
  private final QdrantService qdrantService;
  private final ObjectMapper objectMapper;

  @Override
  public EvaluationJob createJob(EvaluationRequest request) {
    FileEntity cv = fileRepository.findById(request.getCvId())
        .orElseThrow(() -> new RuntimeException("CV not found"));

    FileEntity report = fileRepository.findById(request.getReportId())
        .orElseThrow(() -> new RuntimeException("Report not found"));

    EvaluationJob evaluationJob = EvaluationJob.builder()
        .jobTitle(request.getJobTitle())
        .cvFile(cv)
        .reportFile(report)
        .status(JobStatus.QUEUED)
        .createdAt(LocalDateTime.now())
        .updatedAt(LocalDateTime.now())
        .build();

    return evaluationJobRepository.save(evaluationJob);
  }

  @Override
  public void processEvaluation(String jobId) {
    EvaluationJob job = evaluationJobRepository.findById(jobId)
        .orElseThrow(() -> new RuntimeException("Job not found"));

    try {
      job.setStatus(JobStatus.PROCESSING);
      evaluationJobRepository.save(job);

      String cvText = PdfUtils.extractText(job.getCvFile().getFilepath());
      String reportText = PdfUtils.extractText(job.getReportFile().getFilepath());

      // embed & query Qdrant for relevant contexts
      List<Float> cvVec = geminiService.embedContent(cvText);
      List<String> cvContexts = qdrantService.query(cvVec, 1);

      List<Float> repVec = geminiService.embedContent(reportText);
      List<String> repContexts = qdrantService.query(repVec, 1);

      //prompt untuk scoring rubric CV match evaluation
      List<Float> scoringRubricCvVec = geminiService.embedContent("Scoring Rubric for CV Match Evaluation");
      List<String> scoringRubricCvContexts = qdrantService.query(scoringRubricCvVec, 1);

      //prompt untuk scoring rubric project evaluation
      List<Float> scoringRubricProjVec = geminiService.embedContent("Scoring Rubric for Project Deliverable Evaluation");
      List<String> scoringRubricProjContexts = qdrantService.query(scoringRubricProjVec, 1);

      // build prompts with role definition, structure, and context injection
      String jobDescContext = String.join("\n---\n", cvContexts);
      String rubricCvContext = String.join("\n---\n", scoringRubricCvContexts);
      String cvPrompt =
          "You are an expert technical recruiter evaluating a candidate's CV against a job description.\n"
              + "Use the following context and rubric for assessment.\n\n"
              + "=== Job Description Context ===\n"
              + jobDescContext
              + "\n\n=== Candidate CV ===\n"
              + cvText
              + "\n\n=== Scoring Rubric ===\n"
              + rubricCvContext
              + "\n\nProvide output in strict JSON format:\n"
              + "{\n"
              + "  \"cv_match_rate\": <float between 0 and 1>,\n"
              + "  \"cv_feedback\": \"<concise, specific feedback>\"\n"
              + "}";

      String cvResRaw = geminiService.generateContent(cvPrompt);
      String cvTextJson = extractJsonFromGeminiResponse(cvResRaw);

      String caseContext = String.join("\n---\n", repContexts);
      String rubricProjContext = String.join("\n---\n", scoringRubricProjContexts);
      String projPrompt =
          "You are an expert evaluator assessing a candidate's project deliverable against a case study brief.\n"
              + "Use the provided context and rubric to evaluate performance.\n\n"
              + "=== Case Study Brief Context ===\n"
              + caseContext
              + "\n\n=== Project Report ===\n"
              + reportText
              + "\n\n=== Scoring Rubric ===\n"
              + rubricProjContext
              + "\n\nProvide output in strict JSON format:\n"
              + "{\n"
              + "  \"project_score\": <integer between 1 and 5>,\n"
              + "  \"project_feedback\": \"<clear feedback on strengths and weaknesses>\"\n"
              + "}";

      String projResRaw = geminiService.generateContent(projPrompt);
      String projTextJson = extractJsonFromGeminiResponse(projResRaw);

      String finalPrompt =
          "You are an expert hiring evaluator.\n"
              + "Synthesize the following two JSON evaluations into a cohesive summary of the candidate's overall performance.\n"
              + "Include both quantitative and qualitative observations.\n\n"
              + "=== CV Evaluation ===\n"
              + cvTextJson
              + "\n\n=== Project Evaluation ===\n"
              + projTextJson
              + "\n\nWrite a concise 3–5 sentence summary highlighting overall suitability.";

      String summaryRaw = geminiService.generateContent(finalPrompt);
      String summaryText = extractJsonFromGeminiResponse(summaryRaw);

      JsonNode cvJson = objectMapper.readTree(cvTextJson);
      JsonNode projJson = objectMapper.readTree(projTextJson);

      Result result = new Result();
      result.setCvMatchRate(cvJson.path("cv_match_rate").asDouble());
      result.setCvFeedback(cvJson.path("cv_feedback").asText());
      result.setProjectScore(projJson.path("project_score").asDouble());
      result.setProjectFeedback(projJson.path("project_feedback").asText());
      result.setOverallSummary(summaryText);

      job.setResult(result);
      job.setStatus(JobStatus.COMPLETED);
      job.setUpdatedAt(LocalDateTime.now());
      evaluationJobRepository.save(job);

    } catch (Exception e) {
      job.setStatus(JobStatus.FAILED);
      job.setUpdatedAt(LocalDateTime.now());
      evaluationJobRepository.save(job);
      throw new RuntimeException("Evaluation failed", e);
    }
  }


  @Override
  public JobStatusResponse getJob(String jobId) {
    EvaluationJob job = evaluationJobRepository.findById(jobId)
        .orElseThrow(() -> new RuntimeException("Job not found"));

    return JobStatusResponse.builder()
        .id(jobId)
        .status(job.getStatus().name())
        .result(job.getResult())
        .build();
  }

  private String extractJsonFromGeminiResponse(String rawResponse) {
    try {
      JsonNode root = objectMapper.readTree(rawResponse);
      JsonNode textNode = root.path("candidates").get(0)
          .path("content").path("parts").get(0)
          .path("text");

      if (textNode.isMissingNode() || textNode.asText().isEmpty()) {
        throw new RuntimeException("No text content found in Gemini response");
      }

      // Ambil isi string dan bersihkan dari format markdown (```json ... ```)
      String text = textNode.asText()
          .replaceAll("```json", "")
          .replaceAll("```", "")
          .trim();

      // Kadang Gemini menyisipkan indentasi atau \n ekstra
      return text;
    } catch (Exception e) {
      throw new RuntimeException("Failed to extract JSON text from Gemini response", e);
    }
  }

}
