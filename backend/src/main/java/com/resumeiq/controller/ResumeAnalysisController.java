package com.resumeiq.controller;

import com.resumeiq.dto.analysis.AnalysisResponse;
import com.resumeiq.dto.analysis.JobReadinessResponse;
import com.resumeiq.dto.common.ApiResponse;
import com.resumeiq.entity.User;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.UserRepository;
import com.resumeiq.service.ResumeAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resumes/{resumeId}")
@Tag(name = "Resume Analysis", description = "AI-powered resume analysis and job readiness scoring")
public class ResumeAnalysisController {

    private final ResumeAnalysisService analysisService;
    private final UserRepository userRepository;

    public ResumeAnalysisController(ResumeAnalysisService analysisService,
                                     UserRepository userRepository) {
        this.analysisService = analysisService;
        this.userRepository = userRepository;
    }

    @PostMapping("/analyze")
    @Operation(summary = "Analyze resume", description = "Trigger AI analysis of resume using Gemini")
    public ResponseEntity<ApiResponse<AnalysisResponse>> analyzeResume(
            @PathVariable Long resumeId,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        AnalysisResponse response = analysisService.analyzeResume(resumeId, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Resume analyzed successfully"));
    }

    @GetMapping("/analysis")
    @Operation(summary = "Get analysis", description = "Get saved analysis results for a resume")
    public ResponseEntity<ApiResponse<AnalysisResponse>> getAnalysis(
            @PathVariable Long resumeId,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        AnalysisResponse response = analysisService.getAnalysis(resumeId, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Analysis retrieved successfully"));
    }

    @GetMapping("/job-readiness")
    @Operation(summary = "Get job readiness", description = "Get job readiness score for a resume")
    public ResponseEntity<ApiResponse<JobReadinessResponse>> getJobReadiness(
            @PathVariable Long resumeId,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        JobReadinessResponse response = analysisService.getJobReadiness(resumeId, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Job readiness score retrieved successfully"));
    }

    @PostMapping("/reanalyze")
    @Operation(summary = "Reanalyze resume", description = "Force re-analysis of a resume")
    public ResponseEntity<ApiResponse<AnalysisResponse>> reanalyzeResume(
            @PathVariable Long resumeId,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        AnalysisResponse response = analysisService.reanalyzeResume(resumeId, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Resume reanalyzed successfully"));
    }

    @DeleteMapping("/analysis")
    @Operation(summary = "Delete analysis", description = "Delete analysis and reset resume status")
    public ResponseEntity<ApiResponse<Void>> deleteAnalysis(
            @PathVariable Long resumeId,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        analysisService.deleteAnalysis(resumeId, userId);
        return ResponseEntity.ok(ApiResponse.success("Analysis deleted successfully"));
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return user.getId();
    }
}
