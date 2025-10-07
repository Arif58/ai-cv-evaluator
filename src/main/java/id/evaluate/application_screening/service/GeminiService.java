package id.evaluate.application_screening.service;

import java.util.List;

public interface GeminiService {

  String generateContent(String prompt);
  List<Float> embedContent(String text);
}
