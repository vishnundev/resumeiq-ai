package com.resumeiq.service;

import com.resumeiq.dto.admin.AdminResumeResponse;
import com.resumeiq.dto.admin.AdminStatsResponse;
import com.resumeiq.dto.admin.AdminUserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminService {

    Page<AdminUserResponse> getAllUsers(Pageable pageable, String search);

    void deleteUser(Long userId);

    Page<AdminResumeResponse> getAllResumes(Pageable pageable, String search);

    void deleteResume(Long resumeId);

    AdminStatsResponse getAiUsageStats();
}
