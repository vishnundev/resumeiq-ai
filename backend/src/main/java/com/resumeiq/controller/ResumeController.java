package com.resumeiq.controller;

import com.resumeiq.dto.common.ApiResponse;
import com.resumeiq.dto.resume.ResumeDetailResponse;
import com.resumeiq.dto.resume.ResumeListResponse;
import com.resumeiq.dto.resume.ResumeUploadResponse;
import com.resumeiq.entity.User;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.UserRepository;
import com.resumeiq.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
@Tag(name = "Resume Management", description = "Upload, list, view, download, and delete resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final UserRepository userRepository;

    public ResumeController(ResumeService resumeService, UserRepository userRepository) {
        this.resumeService = resumeService;
        this.userRepository = userRepository;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload resume", description = "Upload a PDF or DOCX resume file (max 10MB)")
    public ResponseEntity<ApiResponse<ResumeUploadResponse>> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("resumeTitle") String resumeTitle,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        ResumeUploadResponse response = resumeService.uploadResume(file, resumeTitle, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Resume uploaded successfully"));
    }

    @GetMapping
    @Operation(summary = "List resumes", description = "Get paginated list of user's resumes with optional search")
    public ResponseEntity<ApiResponse<Page<ResumeListResponse>>> getResumes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ResumeListResponse> resumes = resumeService.getResumes(userId, pageable, search);
        return ResponseEntity.ok(ApiResponse.success(resumes, "Resumes retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get resume details", description = "Get detailed information about a specific resume")
    public ResponseEntity<ApiResponse<ResumeDetailResponse>> getResumeDetail(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        ResumeDetailResponse response = resumeService.getResumeDetail(id, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Resume details retrieved successfully"));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download resume", description = "Download the resume file")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        Resource resource = resumeService.downloadResume(id, userId);
        String contentType = resumeService.getResumeContentType(id, userId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete resume", description = "Soft-delete a resume (file is retained)")
    public ResponseEntity<ApiResponse<Void>> deleteResume(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        resumeService.deleteResume(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Resume deleted successfully"));
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return user.getId();
    }
}
