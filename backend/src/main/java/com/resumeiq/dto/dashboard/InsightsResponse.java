package com.resumeiq.dto.dashboard;

import java.util.List;
import java.util.Map;

public record InsightsResponse(
        List<Integer> scoreDistribution,
        List<String> commonWeaknesses,
        List<String> improvementTrend,
        Map<String, Object> summary
) {}
