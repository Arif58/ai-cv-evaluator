package id.evaluate.application_screening.service;

import java.util.List;
import java.util.Map;

public interface QdrantService {
  void createCollectionIfNotExist();
  void addDocument(String id, List<Float> vector, String text, Map<String,Object> payload);
  List<String> query(List<Float> vector, int topK);
}
