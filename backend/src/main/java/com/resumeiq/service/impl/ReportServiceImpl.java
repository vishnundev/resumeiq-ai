package com.resumeiq.service.impl;

import com.resumeiq.entity.JobReadinessScore;
import com.resumeiq.entity.Resume;
import com.resumeiq.entity.ResumeAnalysis;
import com.resumeiq.entity.User;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.pdf.PdfReportGenerator;
import com.resumeiq.repository.JobReadinessScoreRepository;
import com.resumeiq.repository.ResumeAnalysisRepository;
import com.resumeiq.repository.ResumeRepository;
import com.resumeiq.repository.UserRepository;
import com.resumeiq.service.ReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportServiceImpl implements ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportServiceImpl.class);

    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final JobReadinessScoreRepository jobReadinessRepository;
    private final UserRepository userRepository;
    private final PdfReportGenerator pdfReportGenerator;

    public ReportServiceImpl(ResumeRepository resumeRepository,
                              ResumeAnalysisRepository analysisRepository,
                              JobReadinessScoreRepository jobReadinessRepository,
                              UserRepository userRepository,
                              PdfReportGenerator pdfReportGenerator) {
        this.resumeRepository = resumeRepository;
        this.analysisRepository = analysisRepository;
        this.jobReadinessRepository = jobReadinessRepository;
        this.userRepository = userRepository;
        this.pdfReportGenerator = pdfReportGenerator;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateReport(Long resumeId, Long userId) {
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));

        ResumeAnalysis analysis = analysisRepository.findByResumeId(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Analysis not found for resume id: " + resumeId + ". Please analyze the resume first."));

        JobReadinessScore jobReadiness = jobReadinessRepository.findByResumeId(resumeId).orElse(null);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        log.info("Generating PDF report: resumeId={}, userId={}", resumeId, userId);

        return pdfReportGenerator.generateReport(resume, analysis, jobReadiness, user.getFullName());
    }
}
