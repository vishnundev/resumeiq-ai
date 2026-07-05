package com.resumeiq.service;

import com.resumeiq.dto.dashboard.DashboardResponse;
import com.resumeiq.dto.dashboard.InsightsResponse;

public interface DashboardService {

    DashboardResponse getDashboard(Long userId);

    InsightsResponse getInsights(Long userId);
}
