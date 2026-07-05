package com.resumeiq.dto.analysis;

import java.time.LocalDateTime;
import java.util.List;

public record JobReadinessResponse(
        Long id,
        Long resumeId,
        String resumeTitle,
        Integer score,
        List<String> strengths,
        List<String> missingAreas,
        String reason,
        LocalDateTime generatedAt
) {}
