package com.resumeiq.dto.interview;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record InterviewPrepResponse(
        Long id,
        Long resumeId,
        String resumeTitle,
        String difficulty,
        List<Map<String, Object>> hrQuestions,
        List<Map<String, Object>> technicalQuestions,
        List<Map<String, Object>> projectQuestions,
        List<String> tips,
        LocalDateTime generatedAt
) {}
