package com.resumeiq.service.impl;

import com.resumeiq.dto.admin.AdminResumeResponse;
import com.resumeiq.dto.admin.AdminStatsResponse;
import com.resumeiq.dto.admin.AdminUserResponse;
import com.resumeiq.entity.AiFeature;
import com.resumeiq.entity.Resume;
import com.resumeiq.entity.User;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.AiUsageRepository;
import com.resumeiq.repository.InterviewPrepRepository;
import com.resumeiq.repository.ResumeAnalysisRepository;
import com.resumeiq.repository.ResumeEnhancementRepository;
import com.resumeiq.repository.ResumeRepository;
import com.resumeiq.repository.UserRepository;
import com.resumeiq.service.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminServiceImpl.class);

    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final ResumeEnhancementRepository enhancementRepository;
    private final InterviewPrepRepository interviewPrepRepository;
    private final AiUsageRepository aiUsageRepository;

    public AdminServiceImpl(UserRepository userRepository,
                             ResumeRepository resumeRepository,
                             ResumeAnalysisRepository analysisRepository,
                             ResumeEnhancementRepository enhancementRepository,
                             InterviewPrepRepository interviewPrepRepository,
                             AiUsageRepository aiUsageRepository) {
        this.userRepository = userRepository;
        this.resumeRepository = resumeRepository;
        this.analysisRepository = analysisRepository;
        this.enhancementRepository = enhancementRepository;
        this.interviewPrepRepository = interviewPrepRepository;
        this.aiUsageRepository = aiUsageRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminUserResponse> getAllUsers(Pageable pageable, String search) {
        Page<User> users;

        if (search != null && !search.isBlank()) {
            users = userRepository.searchAllIncludingDeleted(search.trim(), pageable);
        } else {
            users = userRepository.findAllIncludingDeleted(pageable);
        }

        return users.map(user -> {
            long resumeCount = resumeRepository.countByUserId(user.getId());
            return new AdminUserResponse(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole().name(),
                    user.isEnabled(),
                    user.isDeleted(),
                    user.getDeletedAt(),
                    resumeCount,
                    user.getCreatedAt(),
                    user.getUpdatedAt()
            );
        });
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findByIdIncludingDeleted(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        user.setEnabled(false);
        userRepository.save(user);

        // Cascade soft-delete resumes
        List<Resume> userResumes = resumeRepository.findAllByUserId(userId,
                Pageable.unpaged()).getContent();
        for (Resume resume : userResumes) {
            if (!resume.isDeleted()) {
                resume.setDeleted(true);
                resume.setDeletedAt(LocalDateTime.now());
                resumeRepository.save(resume);
            }
        }

        log.info("Admin soft-deleted user: id={}, email={}", userId, user.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminResumeResponse> getAllResumes(Pageable pageable, String search) {
        Page<Resume> resumes;

        if (search != null && !search.isBlank()) {
            resumes = resumeRepository.searchAllIncludingDeleted(search.trim(), pageable);
        } else {
            resumes = resumeRepository.findAllIncludingDeleted(pageable);
        }

        return resumes.map(resume -> new AdminResumeResponse(
                resume.getId(),
                resume.getResumeTitle(),
                resume.getOriginalFilename(),
                resume.getFileType(),
                resume.getFileSize(),
                resume.getStatus().name(),
                resume.getVersion(),
                resume.isDeleted(),
                resume.getDeletedAt(),
                resume.getUser().getId(),
                resume.getUser().getFullName(),
                resume.getUser().getEmail(),
                resume.getCreatedAt(),
                resume.getUpdatedAt()
        ));
    }

    @Override
    @Transactional
    public void deleteResume(Long resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));

        resume.setDeleted(true);
        resume.setDeletedAt(LocalDateTime.now());
        resumeRepository.save(resume);

        log.info("Admin soft-deleted resume: id={}", resumeId);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminStatsResponse getAiUsageStats() {
        long totalUsers = userRepository.countAllIncludingDeleted();
        long totalResumes = resumeRepository.countAllIncludingDeleted();
        long totalAnalyses = analysisRepository.count();
        long totalEnhancements = enhancementRepository.count();
        long totalInterviewPreps = interviewPrepRepository.count();
        long totalTokensUsed = aiUsageRepository.sumAllTokens();
        double avgProcessingTime = aiUsageRepository.averageProcessingTime();

        // Feature breakdown
        Map<String, Long> featureBreakdown = new LinkedHashMap<>();
        List<Object[]> featureCounts = aiUsageRepository.countByFeatureGrouped();
        for (Object[] row : featureCounts) {
            AiFeature feature = (AiFeature) row[0];
            Long count = (Long) row[1];
            featureBreakdown.put(feature.name(), count);
        }

        // Ensure all features appear
        for (AiFeature feature : AiFeature.values()) {
            featureBreakdown.putIfAbsent(feature.name(), 0L);
        }

        // Feature avg processing times
        Map<String, Double> featureAvgTimes = new LinkedHashMap<>();
        for (AiFeature feature : AiFeature.values()) {
            double avgTime = aiUsageRepository.averageProcessingTimeByFeature(feature);
            featureAvgTimes.put(feature.name(), Math.round(avgTime * 10.0) / 10.0);
        }

        return new AdminStatsResponse(
                totalUsers, totalResumes, totalAnalyses, totalEnhancements,
                totalInterviewPreps, totalTokensUsed,
                Math.round(avgProcessingTime * 10.0) / 10.0,
                featureBreakdown, featureAvgTimes
        );
    }
}
