package com.resumeiq.ai;

import com.resumeiq.exception.FileStorageException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;

@Component
public class TextExtractor {

    private static final Logger log = LoggerFactory.getLogger(TextExtractor.class);

    public String extractText(String filePath, String fileType) {
        return switch (fileType) {
            case "application/pdf" -> extractFromPdf(filePath);
            case "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> extractFromDocx(filePath);
            default -> throw new FileStorageException("Unsupported file type for text extraction: " + fileType);
        };
    }

    private String extractFromPdf(String filePath) {
        try {
            File file = Path.of(filePath).toFile();
            try (PDDocument document = Loader.loadPDF(file)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);
                log.debug("Extracted {} characters from PDF: {}", text.length(), filePath);
                return text.trim();
            }
        } catch (IOException e) {
            throw new FileStorageException("Failed to extract text from PDF: " + filePath, e);
        }
    }

    private String extractFromDocx(String filePath) {
        try (FileInputStream fis = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(fis)) {

            StringBuilder text = new StringBuilder();
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                text.append(paragraph.getText()).append("\n");
            }

            String result = text.toString().trim();
            log.debug("Extracted {} characters from DOCX: {}", result.length(), filePath);
            return result;
        } catch (IOException e) {
            throw new FileStorageException("Failed to extract text from DOCX: " + filePath, e);
        }
    }
}
