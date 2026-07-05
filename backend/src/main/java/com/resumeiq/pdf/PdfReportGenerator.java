package com.resumeiq.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.HeaderFooter;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.resumeiq.entity.JobReadinessScore;
import com.resumeiq.entity.Resume;
import com.resumeiq.entity.ResumeAnalysis;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
public class PdfReportGenerator {

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, new Color(49, 46, 129));
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(79, 70, 229));
    private static final Font SECTION_HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, new Color(31, 41, 55));
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
    private static final Font BOLD_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
    private static final Font SCORE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 36, new Color(79, 70, 229));
    private static final Font SMALL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY);
    private static final Font LABEL_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(107, 114, 128));

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

    public byte[] generateReport(Resume resume, ResumeAnalysis analysis,
                                  JobReadinessScore jobReadiness, String generatedBy) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 40, 40, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(document, baos);

            // Footer with page numbers
            HeaderFooter footer = new HeaderFooter(
                    new Phrase("ResumeIQ AI Report — Page ", SMALL_FONT), true);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setBorder(Rectangle.TOP);
            footer.setBorderColor(new Color(229, 231, 235));
            document.setFooter(footer);

            document.open();

            // ── Header ──
            addHeader(document, resume, generatedBy);

            // ── ATS Score ──
            addAtsScore(document, analysis);

            // ── Job Readiness Score ──
            if (jobReadiness != null) {
                addJobReadinessSection(document, jobReadiness);
            }

            // ── Summary ──
            addSection(document, "Summary", analysis.getSummary());

            // ── Score Breakdown ──
            if (analysis.getScoreBreakdown() != null && !analysis.getScoreBreakdown().isEmpty()) {
                addScoreBreakdown(document, analysis.getScoreBreakdown());
            }

            // ── Strengths ──
            addListSection(document, "Strengths", analysis.getStrengths(), new Color(5, 150, 105));

            // ── Weaknesses ──
            addListSection(document, "Weaknesses", analysis.getWeaknesses(), new Color(220, 38, 38));

            // ── Missing Skills ──
            addListSection(document, "Missing Skills", analysis.getMissingSkills(), new Color(217, 119, 6));

            // ── Keywords ──
            if (analysis.getKeywords() != null && !analysis.getKeywords().isEmpty()) {
                addKeywordsSection(document, analysis.getKeywords());
            }

            // ── Suggestions ──
            addListSection(document, "Suggestions for Improvement", analysis.getSuggestions(), new Color(79, 70, 229));

            // ── Grammar Issues ──
            if (analysis.getGrammarIssues() != null && !analysis.getGrammarIssues().isEmpty()) {
                addListSection(document, "Grammar Issues", analysis.getGrammarIssues(), new Color(156, 163, 175));
            }

            // ── Formatting Feedback ──
            if (analysis.getFormattingFeedback() != null && !analysis.getFormattingFeedback().isBlank()) {
                addSection(document, "Formatting Feedback", analysis.getFormattingFeedback());
            }

            // ── Section Analysis ──
            if (analysis.getSectionAnalysis() != null && !analysis.getSectionAnalysis().isEmpty()) {
                addSectionAnalysis(document, analysis.getSectionAnalysis());
            }

            // ── Generation Metadata ──
            addFooterMetadata(document, resume, generatedBy);

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF report: " + e.getMessage(), e);
        }
    }

    private void addHeader(Document document, Resume resume, String generatedBy) throws DocumentException {
        Paragraph title = new Paragraph("ResumeIQ AI", TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph("Resume Analysis Report", SUBTITLE_FONT);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(8);
        document.add(subtitle);

        // Metadata table
        PdfPTable metaTable = new PdfPTable(2);
        metaTable.setWidthPercentage(100);
        metaTable.setSpacingBefore(10);
        metaTable.setSpacingAfter(15);

        addMetaRow(metaTable, "Resume Title", resume.getResumeTitle());
        addMetaRow(metaTable, "File", resume.getOriginalFilename());
        addMetaRow(metaTable, "Version", String.valueOf(resume.getVersion()));
        addMetaRow(metaTable, "Uploaded", resume.getCreatedAt().format(DATE_FORMATTER));
        addMetaRow(metaTable, "Generated On", LocalDateTime.now().format(DATE_FORMATTER));
        addMetaRow(metaTable, "Generated By", generatedBy);

        document.add(metaTable);

        // Separator line
        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        PdfPCell sepCell = new PdfPCell();
        sepCell.setBorder(Rectangle.BOTTOM);
        sepCell.setBorderColor(new Color(79, 70, 229));
        sepCell.setBorderWidth(2);
        sepCell.setFixedHeight(3);
        separator.addCell(sepCell);
        separator.setSpacingAfter(15);
        document.add(separator);
    }

    private void addMetaRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, LABEL_FONT));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(3);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, BODY_FONT));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(3);
        table.addCell(valueCell);
    }

    private void addAtsScore(Document document, ResumeAnalysis analysis) throws DocumentException {
        Paragraph header = new Paragraph("ATS Compatibility Score", SECTION_HEADER_FONT);
        header.setSpacingBefore(10);
        document.add(header);

        PdfPTable scoreTable = new PdfPTable(1);
        scoreTable.setWidthPercentage(40);
        scoreTable.setHorizontalAlignment(Element.ALIGN_CENTER);
        scoreTable.setSpacingBefore(5);
        scoreTable.setSpacingAfter(15);

        Color scoreColor = getScoreColor(analysis.getAtsScore());

        PdfPCell scoreCell = new PdfPCell();
        scoreCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        scoreCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        scoreCell.setPadding(15);
        scoreCell.setBorderColor(scoreColor);
        scoreCell.setBorderWidth(3);
        scoreCell.setBackgroundColor(new Color(scoreColor.getRed(), scoreColor.getGreen(), scoreColor.getBlue(), 20));

        Font dynamicScoreFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 36, scoreColor);
        Paragraph scorePara = new Paragraph(analysis.getAtsScore() + " / 100", dynamicScoreFont);
        scorePara.setAlignment(Element.ALIGN_CENTER);
        scoreCell.addElement(scorePara);

        String rating = getScoreRating(analysis.getAtsScore());
        Paragraph ratingPara = new Paragraph(rating, FontFactory.getFont(FontFactory.HELVETICA, 11, scoreColor));
        ratingPara.setAlignment(Element.ALIGN_CENTER);
        scoreCell.addElement(ratingPara);

        scoreTable.addCell(scoreCell);
        document.add(scoreTable);
    }

    private void addJobReadinessSection(Document document, JobReadinessScore jobReadiness) throws DocumentException {
        Paragraph header = new Paragraph("Job Readiness Score", SECTION_HEADER_FONT);
        header.setSpacingBefore(5);
        document.add(header);

        Color scoreColor = getScoreColor(jobReadiness.getScore());
        Paragraph scorePara = new Paragraph(jobReadiness.getScore() + " / 100",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, scoreColor));
        scorePara.setSpacingBefore(5);
        document.add(scorePara);

        if (jobReadiness.getReason() != null && !jobReadiness.getReason().isBlank()) {
            Paragraph reason = new Paragraph(jobReadiness.getReason(), BODY_FONT);
            reason.setSpacingBefore(5);
            reason.setSpacingAfter(5);
            document.add(reason);
        }

        if (jobReadiness.getStrengths() != null && !jobReadiness.getStrengths().isEmpty()) {
            Paragraph strengthsHeader = new Paragraph("Strengths:", BOLD_FONT);
            strengthsHeader.setSpacingBefore(3);
            document.add(strengthsHeader);
            for (String strength : jobReadiness.getStrengths()) {
                Paragraph item = new Paragraph("  ✓ " + strength, BODY_FONT);
                document.add(item);
            }
        }

        if (jobReadiness.getMissingAreas() != null && !jobReadiness.getMissingAreas().isEmpty()) {
            Paragraph missingHeader = new Paragraph("Missing Areas:", BOLD_FONT);
            missingHeader.setSpacingBefore(3);
            document.add(missingHeader);
            for (String area : jobReadiness.getMissingAreas()) {
                Paragraph item = new Paragraph("  ✗ " + area, BODY_FONT);
                document.add(item);
            }
        }

        addSpacer(document);
    }

    private void addSection(Document document, String title, String content) throws DocumentException {
        if (content == null || content.isBlank()) return;

        Paragraph header = new Paragraph(title, SECTION_HEADER_FONT);
        header.setSpacingBefore(10);
        header.setSpacingAfter(5);
        document.add(header);

        Paragraph body = new Paragraph(content, BODY_FONT);
        body.setSpacingAfter(10);
        document.add(body);
    }

    private void addListSection(Document document, String title, List<String> items, Color bulletColor) throws DocumentException {
        if (items == null || items.isEmpty()) return;

        Paragraph header = new Paragraph(title, SECTION_HEADER_FONT);
        header.setSpacingBefore(10);
        header.setSpacingAfter(5);
        document.add(header);

        for (String item : items) {
            Font bulletFont = FontFactory.getFont(FontFactory.HELVETICA, 10, bulletColor);
            Paragraph para = new Paragraph();
            para.add(new Phrase("  • ", bulletFont));
            para.add(new Phrase(item, BODY_FONT));
            document.add(para);
        }

        addSpacer(document);
    }

    private void addScoreBreakdown(Document document, Map<String, Integer> scoreBreakdown) throws DocumentException {
        Paragraph header = new Paragraph("Score Breakdown", SECTION_HEADER_FONT);
        header.setSpacingBefore(10);
        header.setSpacingAfter(5);
        document.add(header);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(70);
        table.setWidths(new float[]{60, 40});
        table.setSpacingAfter(15);

        // Table header
        PdfPCell headerCell1 = createTableHeaderCell("Category");
        PdfPCell headerCell2 = createTableHeaderCell("Score");
        table.addCell(headerCell1);
        table.addCell(headerCell2);

        for (Map.Entry<String, Integer> entry : scoreBreakdown.entrySet()) {
            String category = entry.getKey().substring(0, 1).toUpperCase() + entry.getKey().substring(1);
            Integer score = entry.getValue();

            PdfPCell catCell = new PdfPCell(new Phrase(category, BODY_FONT));
            catCell.setPadding(6);
            catCell.setBorderColor(new Color(229, 231, 235));
            table.addCell(catCell);

            Color scoreColor = getScoreColor(score);
            PdfPCell scoreCell = new PdfPCell(new Phrase(score + " / 100",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, scoreColor)));
            scoreCell.setPadding(6);
            scoreCell.setBorderColor(new Color(229, 231, 235));
            scoreCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(scoreCell);
        }

        document.add(table);
    }

    private void addKeywordsSection(Document document, List<String> keywords) throws DocumentException {
        Paragraph header = new Paragraph("Identified Keywords", SECTION_HEADER_FONT);
        header.setSpacingBefore(10);
        header.setSpacingAfter(5);
        document.add(header);

        StringBuilder keywordLine = new StringBuilder();
        for (int i = 0; i < keywords.size(); i++) {
            keywordLine.append(keywords.get(i));
            if (i < keywords.size() - 1) {
                keywordLine.append("  |  ");
            }
        }

        Paragraph keywordPara = new Paragraph(keywordLine.toString(),
                FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(79, 70, 229)));
        keywordPara.setSpacingAfter(10);
        document.add(keywordPara);
    }

    private void addSectionAnalysis(Document document, List<Map<String, Object>> sectionAnalysis) throws DocumentException {
        Paragraph header = new Paragraph("Section-by-Section Analysis", SECTION_HEADER_FONT);
        header.setSpacingBefore(10);
        header.setSpacingAfter(5);
        document.add(header);

        for (Map<String, Object> section : sectionAnalysis) {
            String sectionName = section.getOrDefault("section", "Unknown").toString();
            Object scoreObj = section.get("score");
            int score = scoreObj instanceof Number ? ((Number) scoreObj).intValue() : 0;
            String feedback = section.getOrDefault("feedback", "").toString();

            Color sColor = getScoreColor(score);
            Paragraph sectionPara = new Paragraph();
            sectionPara.add(new Phrase(sectionName + " — ", BOLD_FONT));
            sectionPara.add(new Phrase(score + "/100", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, sColor)));
            sectionPara.setSpacingBefore(3);
            document.add(sectionPara);

            if (!feedback.isBlank()) {
                Paragraph feedbackPara = new Paragraph("    " + feedback, BODY_FONT);
                feedbackPara.setSpacingAfter(3);
                document.add(feedbackPara);
            }
        }

        addSpacer(document);
    }

    private void addFooterMetadata(Document document, Resume resume, String generatedBy) throws DocumentException {
        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        PdfPCell sepCell = new PdfPCell();
        sepCell.setBorder(Rectangle.TOP);
        sepCell.setBorderColor(new Color(229, 231, 235));
        sepCell.setBorderWidth(1);
        sepCell.setFixedHeight(2);
        separator.addCell(sepCell);
        separator.setSpacingBefore(20);
        document.add(separator);

        Paragraph footer = new Paragraph(
                "Generated by ResumeIQ AI on " + LocalDateTime.now().format(DATE_FORMATTER) +
                        " | Report for " + generatedBy + " | Resume v" + resume.getVersion(),
                SMALL_FONT);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(5);
        document.add(footer);
    }

    private PdfPCell createTableHeaderCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
        cell.setBackgroundColor(new Color(79, 70, 229));
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorderColor(new Color(79, 70, 229));
        return cell;
    }

    private Color getScoreColor(int score) {
        if (score >= 80) return new Color(5, 150, 105);  // green
        if (score >= 60) return new Color(217, 119, 6);   // amber
        return new Color(220, 38, 38);                     // red
    }

    private String getScoreRating(int score) {
        if (score >= 90) return "Excellent";
        if (score >= 80) return "Very Good";
        if (score >= 70) return "Good";
        if (score >= 60) return "Average";
        if (score >= 50) return "Below Average";
        return "Needs Improvement";
    }

    private void addSpacer(Document document) throws DocumentException {
        Paragraph spacer = new Paragraph(" ");
        spacer.setSpacingAfter(5);
        document.add(spacer);
    }
}
