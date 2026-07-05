package com.resumeiq.mapper;

import com.resumeiq.dto.resume.ResumeDetailResponse;
import com.resumeiq.dto.resume.ResumeListResponse;
import com.resumeiq.dto.resume.ResumeUploadResponse;
import com.resumeiq.entity.Resume;
import org.springframework.stereotype.Component;

@Component
public class ResumeMapper {

    public ResumeUploadResponse toUploadResponse(Resume resume) {
        return new ResumeUploadResponse(
                resume.getId(),
                resume.getResumeTitle(),
                resume.getVersion(),
                resume.getOriginalFilename(),
                resume.getFileType(),
                resume.getFileSize(),
                resume.getStatus().name(),
                resume.getCreatedAt()
        );
    }

    public ResumeListResponse toListResponse(Resume resume, boolean hasAnalysis) {
        return new ResumeListResponse(
                resume.getId(),
                resume.getResumeTitle(),
                resume.getVersion(),
                resume.getOriginalFilename(),
                resume.getFileType(),
                resume.getFileSize(),
                resume.getStatus().name(),
                hasAnalysis,
                resume.getCreatedAt(),
                resume.getUpdatedAt()
        );
    }

    public ResumeDetailResponse toDetailResponse(Resume resume, boolean hasAnalysis,
                                                   boolean hasEnhancements, boolean hasInterviewPrep) {
        return new ResumeDetailResponse(
                resume.getId(),
                resume.getResumeTitle(),
                resume.getVersion(),
                resume.getOriginalFilename(),
                resume.getFileType(),
                resume.getFileSize(),
                resume.getStatus().name(),
                hasAnalysis,
                hasEnhancements,
                hasInterviewPrep,
                resume.getCreatedAt(),
                resume.getUpdatedAt()
        );
    }
}
