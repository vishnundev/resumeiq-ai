package com.resumeiq.dto.resume;

import java.time.LocalDateTime;

public record ResumeUploadResponse(
        Long id,
        String resumeTitle,
        Integer version,
        String originalFilename,
        String fileType,
        Long fileSize,
        String status,
        LocalDateTime createdAt
) {}
