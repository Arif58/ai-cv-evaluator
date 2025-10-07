package id.evaluate.application_screening.initializer;

import id.evaluate.application_screening.service.GeminiService;
import id.evaluate.application_screening.service.QdrantService;
import id.evaluate.application_screening.utils.PdfUtils;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class QdrantInitializer implements CommandLineRunner {
  private final QdrantService qdrantService;
  private final GeminiService geminiService;


  @Override
  public void run(String... args) throws Exception {
    qdrantService.createCollectionIfNotExist();

    Path docs = Path.of("/Users/rivaldyarif/Downloads/Rakamin/application-screening/uploads/internal");
    String jobDescriptionFilePath = docs + "/Job Description.pdf";
    String caseStudyBriefFilePath = docs + "/Case Study Brief.pdf";
    String scoringRubricFilePath = docs + "/Scoring Rubric.pdf";

    Map<String, String> toIngest = Map.of(
        "job_description", PdfUtils.extractText(jobDescriptionFilePath),
        "case_study_brief", PdfUtils.extractText(caseStudyBriefFilePath),
        "scoring_rubric", PdfUtils.extractText(scoringRubricFilePath)
    );

    for (var entry : toIngest.entrySet()) {
      String id = UUID.nameUUIDFromBytes(entry.getKey().getBytes()).toString();;
      String text = entry.getValue();
      List<Float> vector = geminiService.embedContent(text);
      qdrantService.addDocument(id, vector, text, Map.of("type",id));
    }
  }
}
