package com.resumeiq.dto.resume;

import java.time.LocalDateTime;

public record ResumeListResponse(
        Long id,
        String resumeTitle,
        Integer version,
        String originalFilename,
        String fileType,
        Long fileSize,
        String status,
        boolean hasAnalysis,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
