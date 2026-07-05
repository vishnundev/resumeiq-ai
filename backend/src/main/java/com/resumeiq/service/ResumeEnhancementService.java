package com.resumeiq.service;

import com.resumeiq.dto.enhancement.EnhancementResponse;

import java.util.List;

public interface ResumeEnhancementService {

    EnhancementResponse enhanceResume(Long resumeId, String type, Long userId);

    List<EnhancementResponse> getEnhancements(Long resumeId, Long userId);

    EnhancementResponse getEnhancement(Long resumeId, String type, Long userId);
}
