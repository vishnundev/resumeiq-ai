package com.resumeiq.dto.enhancement;

import java.time.LocalDateTime;

public record EnhancementResponse(
        Long id,
        Long resumeId,
        String resumeTitle,
        String enhancementType,
        String originalContent,
        String enhancedContent,
        LocalDateTime generatedAt
) {}
