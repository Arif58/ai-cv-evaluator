package id.evaluate.application_screening.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.evaluate.application_screening.service.GeminiService;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class GeminiServiceImpl implements GeminiService {
  @Resource(name = "geminiWebClient")
  private final WebClient geminiWebClient;
  @Value("${gemini.model}")
  private String geminiModel;
  private final ObjectMapper objectMapper;

  @Override
  public String generateContent(String prompt) {
    Map<String,Object> body = Map.of(
        "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
    );

    String resp = geminiWebClient.post()
        .uri("/{model}:generateContent", geminiModel)
        .bodyValue(body)
        .retrieve()
        .bodyToMono(String.class)
        .block();

    return resp;
  }

  @Override
  public List<Float> embedContent(String text) {
    Map<String, Object> body = Map.of("content", Map.of("parts", List.of(Map.of("text", text))));
    String resp = geminiWebClient.post()
        .uri("/{model}:embedContent", "gemini-embedding-001") // adjust model name for embedding
        .bodyValue(body)
        .retrieve()
        .bodyToMono(String.class)
        .block();
    try {
      JsonNode root = objectMapper.readTree(resp);
      // Example extraction; real path depends on Gemini response shape
      JsonNode values = root.at("/embedding/values");
      List<Float> vec = new ArrayList<>();
      values.forEach(n -> vec.add((float) n.asDouble()));
      return vec;
    } catch (Exception e) {
      throw new RuntimeException("Failed to parse embedding response", e);
    }
  }
}
