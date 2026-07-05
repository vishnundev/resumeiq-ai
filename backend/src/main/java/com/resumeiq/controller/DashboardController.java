package com.resumeiq.controller;

import com.resumeiq.dto.common.ApiResponse;
import com.resumeiq.dto.dashboard.DashboardResponse;
import com.resumeiq.dto.dashboard.InsightsResponse;
import com.resumeiq.entity.User;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.UserRepository;
import com.resumeiq.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "User dashboard with key metrics and insights")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    public DashboardController(DashboardService dashboardService, UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;
    }

    @GetMapping
    @Operation(summary = "Get dashboard", description = "Get user dashboard data with metrics and activity")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        DashboardResponse response = dashboardService.getDashboard(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Dashboard data retrieved successfully"));
    }

    @GetMapping("/insights")
    @Operation(summary = "Get insights", description = "Get overall insights including score distribution and trends")
    public ResponseEntity<ApiResponse<InsightsResponse>> getInsights(Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        InsightsResponse response = dashboardService.getInsights(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Insights retrieved successfully"));
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return user.getId();
    }
}
