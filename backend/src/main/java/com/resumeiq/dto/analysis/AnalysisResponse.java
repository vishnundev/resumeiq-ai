package com.resumeiq.dto.analysis;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record AnalysisResponse(
        Long id,
        Long resumeId,
        String resumeTitle,
        Integer atsScore,
        String summary,
        List<String> strengths,
        List<String> weaknesses,
        List<String> missingSkills,
        List<String> keywords,
        List<String> grammarIssues,
        String formattingFeedback,
        List<Map<String, Object>> sectionAnalysis,
        List<String> suggestions,
        Map<String, Integer> scoreBreakdown,
        LocalDateTime analyzedAt
) {}
