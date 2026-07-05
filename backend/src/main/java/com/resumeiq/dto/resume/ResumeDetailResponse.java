package com.resumeiq.dto.resume;

import java.time.LocalDateTime;

public record ResumeDetailResponse(
        Long id,
        String resumeTitle,
        Integer version,
        String originalFilename,
        String fileType,
        Long fileSize,
        String status,
        boolean hasAnalysis,
        boolean hasEnhancements,
        boolean hasInterviewPrep,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
