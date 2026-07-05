package com.resumeiq.dto.interview;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record InterviewPrepRequest(
        @NotBlank(message = "Difficulty level is required")
        @Pattern(regexp = "EASY|MEDIUM|HARD", message = "Difficulty must be EASY, MEDIUM, or HARD")
        String difficulty
) {}
