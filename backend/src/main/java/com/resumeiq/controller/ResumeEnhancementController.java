package com.resumeiq.controller;

import com.resumeiq.dto.common.ApiResponse;
import com.resumeiq.dto.enhancement.EnhancementRequest;
import com.resumeiq.dto.enhancement.EnhancementResponse;
import com.resumeiq.entity.User;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.UserRepository;
import com.resumeiq.service.ResumeEnhancementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/resumes/{resumeId}")
@Tag(name = "Resume Enhancement", description = "AI-powered resume content enhancement")
public class ResumeEnhancementController {

    private final ResumeEnhancementService enhancementService;
    private final UserRepository userRepository;

    public ResumeEnhancementController(ResumeEnhancementService enhancementService,
                                        UserRepository userRepository) {
        this.enhancementService = enhancementService;
        this.userRepository = userRepository;
    }

    @PostMapping("/enhance")
    @Operation(summary = "Enhance resume", description = "Generate AI-enhanced content for a resume section")
    public ResponseEntity<ApiResponse<EnhancementResponse>> enhanceResume(
            @PathVariable Long resumeId,
            @Valid @RequestBody EnhancementRequest request,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        EnhancementResponse response = enhancementService.enhanceResume(resumeId, request.type(), userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Resume enhanced successfully"));
    }

    @GetMapping("/enhancements")
    @Operation(summary = "List enhancements", description = "Get all enhancements for a resume")
    public ResponseEntity<ApiResponse<List<EnhancementResponse>>> getEnhancements(
            @PathVariable Long resumeId,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        List<EnhancementResponse> response = enhancementService.getEnhancements(resumeId, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Enhancements retrieved successfully"));
    }

    @GetMapping("/enhancements/{type}")
    @Operation(summary = "Get enhancement", description = "Get a specific enhancement type for a resume")
    public ResponseEntity<ApiResponse<EnhancementResponse>> getEnhancement(
            @PathVariable Long resumeId,
            @PathVariable String type,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        EnhancementResponse response = enhancementService.getEnhancement(resumeId, type, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Enhancement retrieved successfully"));
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return user.getId();
    }
}
