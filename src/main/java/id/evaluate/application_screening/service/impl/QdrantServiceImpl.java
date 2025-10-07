package id.evaluate.application_screening.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.evaluate.application_screening.service.QdrantService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class QdrantServiceImpl implements QdrantService {

  private final WebClient webClient = WebClient.create();
  @Value("${qdrant.base-url}")
  private String baseUrl;
  @Value("${qdrant.collection}")
  private String collection;
  @Value("${qdrant.vector-size:1536}")
  private int vectorSize;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public void createCollectionIfNotExist() {
    Map<String,Object> body = Map.of("vectors", Map.of("size", vectorSize, "distance","Cosine"));
    webClient.put()
        .uri(baseUrl + "/collections/" + collection)
        .bodyValue(body)
        .retrieve()
        .bodyToMono(String.class)
        .onErrorResume(e -> Mono.empty())
        .block();
  }

  @Override
  public void addDocument(String id, List<Float> vector, String text, Map<String, Object> payload) {
    Map<String, Object> body = Map.of(
        "ids", List.of(id),
        "vectors", List.of(vector),
        "payloads", List.of(Map.of("text", text, "meta", payload))
    );


    try {
      // Cetak body JSON untuk debug
      String jsonBody = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(body);
      System.out.println(jsonBody);
      webClient.post()
          .uri(baseUrl + "/collections/" + collection + "/points?wait=true")
          .bodyValue(body)
          .retrieve()
          .bodyToMono(String.class)
          .onErrorResume(e -> {
            System.err.println("Error while sending to Qdrant: " + e.getMessage());
            return Mono.empty();
          })
          .block();

    } catch (Exception e) {
      throw new RuntimeException("Failed to send document to Qdrant", e);
    }

  }

  @Override
  public List<String> query(List<Float> vector, int topK) {
    Map<String,Object> body = Map.of("vector", vector, "limit", topK);
    String resp = webClient.post()
        .uri(baseUrl + "/collections/" + collection + "/points/search")
        .bodyValue(body)
        .retrieve()
        .bodyToMono(String.class)
        .block();
    try {
      JsonNode root = objectMapper.readTree(resp);
      List<String> results = new ArrayList<>();
      root.at("/result").forEach(n -> {
        JsonNode payload = n.get("payload");
        if (payload != null && payload.has("text")) {
          results.add(payload.get("text").asText());
        }
      });
      return results;
    } catch (Exception e) {
      throw new RuntimeException("Failed parse qdrant search response", e);
    }
  }
}
