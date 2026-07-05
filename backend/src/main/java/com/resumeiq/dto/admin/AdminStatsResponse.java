package com.resumeiq.dto.admin;

import java.util.Map;

public record AdminStatsResponse(
        long totalUsers,
        long totalResumes,
        long totalAnalyses,
        long totalEnhancements,
        long totalInterviewPreps,
        long totalTokensUsed,
        double averageProcessingTimeMs,
        Map<String, Long> featureBreakdown,
        Map<String, Double> featureAvgProcessingTime
) {}
