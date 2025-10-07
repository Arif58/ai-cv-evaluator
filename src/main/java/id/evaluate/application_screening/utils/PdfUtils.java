package id.evaluate.application_screening.utils;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;

public class PdfUtils {
  public static String extractText(String filePath) {
    try (PDDocument document = PDDocument.load(new File(filePath))) {
      PDFTextStripper stripper = new PDFTextStripper();
      return stripper.getText(document);
    } catch (IOException e) {
      throw new RuntimeException("Failed to read PDF file: " + filePath, e);
    }
  }
}
