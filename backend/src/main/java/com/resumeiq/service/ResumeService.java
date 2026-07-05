package com.resumeiq.service;

import com.resumeiq.dto.resume.ResumeDetailResponse;
import com.resumeiq.dto.resume.ResumeListResponse;
import com.resumeiq.dto.resume.ResumeUploadResponse;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeService {

    ResumeUploadResponse uploadResume(MultipartFile file, String resumeTitle, Long userId);

    Page<ResumeListResponse> getResumes(Long userId, Pageable pageable, String search);

    ResumeDetailResponse getResumeDetail(Long resumeId, Long userId);

    Resource downloadResume(Long resumeId, Long userId);

    String getResumeContentType(Long resumeId, Long userId);

    void deleteResume(Long resumeId, Long userId);
}
