package com.resumeiq.dto.enhancement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EnhancementRequest(
        @NotBlank(message = "Enhancement type is required")
        @Pattern(regexp = "SUMMARY|PROJECTS|SKILLS", message = "Enhancement type must be SUMMARY, PROJECTS, or SKILLS")
        String type
) {}
