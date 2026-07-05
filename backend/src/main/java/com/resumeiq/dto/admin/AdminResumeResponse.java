package com.resumeiq.dto.admin;

import java.time.LocalDateTime;

public record AdminResumeResponse(
        Long id,
        String resumeTitle,
        String originalFilename,
        String fileType,
        Long fileSize,
        String status,
        Integer version,
        boolean deleted,
        LocalDateTime deletedAt,
        Long userId,
        String userFullName,
        String userEmail,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
