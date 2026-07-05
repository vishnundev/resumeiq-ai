package com.resumeiq.dto.admin;

import java.time.LocalDateTime;

public record AdminUserResponse(
        Long id,
        String fullName,
        String email,
        String role,
        boolean enabled,
        boolean deleted,
        LocalDateTime deletedAt,
        long resumeCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
