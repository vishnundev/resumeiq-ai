package com.resumeiq.service;

import com.resumeiq.dto.analysis.AnalysisResponse;
import com.resumeiq.dto.analysis.JobReadinessResponse;

public interface ResumeAnalysisService {

    AnalysisResponse analyzeResume(Long resumeId, Long userId);

    AnalysisResponse getAnalysis(Long resumeId, Long userId);

    JobReadinessResponse getJobReadiness(Long resumeId, Long userId);

    AnalysisResponse reanalyzeResume(Long resumeId, Long userId);

    void deleteAnalysis(Long resumeId, Long userId);
}
