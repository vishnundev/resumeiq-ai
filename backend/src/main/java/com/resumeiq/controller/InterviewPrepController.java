package com.resumeiq.controller;

import com.resumeiq.dto.common.ApiResponse;
import com.resumeiq.dto.interview.InterviewPrepRequest;
import com.resumeiq.dto.interview.InterviewPrepResponse;
import com.resumeiq.entity.User;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.UserRepository;
import com.resumeiq.service.InterviewPrepService;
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
@Tag(name = "Interview Preparation", description = "AI-generated interview questions and tips")
public class InterviewPrepController {

    private final InterviewPrepService interviewPrepService;
    private final UserRepository userRepository;

    public InterviewPrepController(InterviewPrepService interviewPrepService,
                                    UserRepository userRepository) {
        this.interviewPrepService = interviewPrepService;
        this.userRepository = userRepository;
    }

    @PostMapping("/interview-prep")
    @Operation(summary = "Generate interview prep", description = "Generate interview questions based on resume with difficulty level")
    public ResponseEntity<ApiResponse<InterviewPrepResponse>> generateInterviewPrep(
            @PathVariable Long resumeId,
            @Valid @RequestBody InterviewPrepRequest request,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        InterviewPrepResponse response = interviewPrepService.generateInterviewPrep(
                resumeId, request.difficulty(), userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Interview prep generated successfully"));
    }

    @GetMapping("/interview-prep")
    @Operation(summary = "Get interview prep", description = "Get all saved interview prep for a resume")
    public ResponseEntity<ApiResponse<List<InterviewPrepResponse>>> getInterviewPrep(
            @PathVariable Long resumeId,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        List<InterviewPrepResponse> response = interviewPrepService.getInterviewPrep(resumeId, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Interview prep retrieved successfully"));
    }

    @GetMapping("/interview-prep/{difficulty}")
    @Operation(summary = "Get interview prep by difficulty", description = "Get interview prep for a specific difficulty level")
    public ResponseEntity<ApiResponse<InterviewPrepResponse>> getInterviewPrepByDifficulty(
            @PathVariable Long resumeId,
            @PathVariable String difficulty,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        InterviewPrepResponse response = interviewPrepService.getInterviewPrepByDifficulty(
                resumeId, difficulty, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Interview prep retrieved successfully"));
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return user.getId();
    }
}
