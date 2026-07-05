package com.resumeiq.controller;

import com.resumeiq.dto.admin.AdminResumeResponse;
import com.resumeiq.dto.admin.AdminStatsResponse;
import com.resumeiq.dto.admin.AdminUserResponse;
import com.resumeiq.dto.common.ApiResponse;
import com.resumeiq.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Admin panel — user management, resume oversight, AI usage statistics")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    @Operation(summary = "List all users", description = "Paginated list of all users (including soft-deleted)")
    public ResponseEntity<ApiResponse<Page<AdminUserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AdminUserResponse> users = adminService.getAllUsers(pageable, search);
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Delete user", description = "Soft-delete a user and cascade soft-delete their resumes")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
    }

    @GetMapping("/resumes")
    @Operation(summary = "List all resumes", description = "Paginated list of all resumes across users (including soft-deleted)")
    public ResponseEntity<ApiResponse<Page<AdminResumeResponse>>> getAllResumes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AdminResumeResponse> resumes = adminService.getAllResumes(pageable, search);
        return ResponseEntity.ok(ApiResponse.success(resumes, "Resumes retrieved successfully"));
    }

    @DeleteMapping("/resumes/{id}")
    @Operation(summary = "Delete resume", description = "Admin soft-delete a resume")
    public ResponseEntity<ApiResponse<Void>> deleteResume(@PathVariable Long id) {
        adminService.deleteResume(id);
        return ResponseEntity.ok(ApiResponse.success("Resume deleted successfully"));
    }

    @GetMapping("/stats")
    @Operation(summary = "AI usage statistics", description = "Get comprehensive AI usage statistics from AI_USAGES table")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getAiUsageStats() {
        AdminStatsResponse stats = adminService.getAiUsageStats();
        return ResponseEntity.ok(ApiResponse.success(stats, "Statistics retrieved successfully"));
    }
}
