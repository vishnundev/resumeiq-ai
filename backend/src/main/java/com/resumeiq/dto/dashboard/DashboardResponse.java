package com.resumeiq.dto.dashboard;

import java.time.LocalDateTime;
import java.util.Map;

public record DashboardResponse(
        long resumeCount,
        long analysisCount,
        LatestResume latestResume,
        Integer latestAtsScore,
        double averageAtsScore,
        LastAnalysis lastAnalysis,
        Map<String, Long> resumeStatusBreakdown,
        String overallInsights
) {
    public record LatestResume(
            Long id,
            String title,
            String status,
            LocalDateTime uploadedAt
    ) {}

    public record LastAnalysis(
            Long resumeId,
            String resumeTitle,
            Integer atsScore,
            LocalDateTime analyzedAt
    ) {}
}
