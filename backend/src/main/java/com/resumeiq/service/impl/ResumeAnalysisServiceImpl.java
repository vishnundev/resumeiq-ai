package com.resumeiq.service.impl;

import com.resumeiq.ai.GeminiPromptBuilder;
import com.resumeiq.ai.GeminiResponseParser;
import com.resumeiq.ai.GeminiService;
import com.resumeiq.ai.TextExtractor;
import com.resumeiq.dto.analysis.AnalysisResponse;
import com.resumeiq.dto.analysis.JobReadinessResponse;
import com.resumeiq.entity.AiFeature;
import com.resumeiq.entity.JobReadinessScore;
import com.resumeiq.entity.Resume;
import com.resumeiq.entity.ResumeAnalysis;
import com.resumeiq.entity.ResumeStatus;
import com.resumeiq.exception.BadRequestException;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.mapper.AnalysisMapper;
import com.resumeiq.mapper.JobReadinessMapper;
import com.resumeiq.repository.JobReadinessScoreRepository;
import com.resumeiq.repository.ResumeAnalysisRepository;
import com.resumeiq.repository.ResumeRepository;
import com.resumeiq.service.ResumeAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class ResumeAnalysisServiceImpl implements ResumeAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(ResumeAnalysisServiceImpl.class);

    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final JobReadinessScoreRepository jobReadinessRepository;
    private final GeminiService geminiService;
    private final GeminiPromptBuilder promptBuilder;
    private final GeminiResponseParser responseParser;
    private final TextExtractor textExtractor;
    private final AnalysisMapper analysisMapper;
    private final JobReadinessMapper jobReadinessMapper;

    public ResumeAnalysisServiceImpl(ResumeRepository resumeRepository,
                                      ResumeAnalysisRepository analysisRepository,
                                      JobReadinessScoreRepository jobReadinessRepository,
                                      GeminiService geminiService,
                                      GeminiPromptBuilder promptBuilder,
                                      GeminiResponseParser responseParser,
                                      TextExtractor textExtractor,
                                      AnalysisMapper analysisMapper,
                                      JobReadinessMapper jobReadinessMapper) {
        this.resumeRepository = resumeRepository;
        this.analysisRepository = analysisRepository;
        this.jobReadinessRepository = jobReadinessRepository;
        this.geminiService = geminiService;
        this.promptBuilder = promptBuilder;
        this.responseParser = responseParser;
        this.textExtractor = textExtractor;
        this.analysisMapper = analysisMapper;
        this.jobReadinessMapper = jobReadinessMapper;
    }

    @Override
    @Transactional
    public AnalysisResponse analyzeResume(Long resumeId, Long userId) {
        Resume resume = findResumeByIdAndUserId(resumeId, userId);

        if (analysisRepository.existsByResumeId(resumeId)) {
            throw new BadRequestException("Resume has already been analyzed. Use reanalyze to run again.");
        }

        return performAnalysis(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public AnalysisResponse getAnalysis(Long resumeId, Long userId) {
        findResumeByIdAndUserId(resumeId, userId);

        ResumeAnalysis analysis = analysisRepository.findByResumeId(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found for resume id: " + resumeId));

        return analysisMapper.toResponse(analysis);
    }

    @Override
    @Transactional(readOnly = true)
    public JobReadinessResponse getJobReadiness(Long resumeId, Long userId) {
        findResumeByIdAndUserId(resumeId, userId);

        JobReadinessScore jobReadiness = jobReadinessRepository.findByResumeId(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Job readiness score not found for resume id: " + resumeId));

        return jobReadinessMapper.toResponse(jobReadiness);
    }

    @Override
    @Transactional
    public AnalysisResponse reanalyzeResume(Long resumeId, Long userId) {
        Resume resume = findResumeByIdAndUserId(resumeId, userId);

        // Delete existing analysis and job readiness
        analysisRepository.findByResumeId(resumeId).ifPresent(a -> analysisRepository.delete(a));
        jobReadinessRepository.findByResumeId(resumeId).ifPresent(j -> jobReadinessRepository.delete(j));

        return performAnalysis(resume);
    }

    @Override
    @Transactional
    public void deleteAnalysis(Long resumeId, Long userId) {
        findResumeByIdAndUserId(resumeId, userId);

        analysisRepository.findByResumeId(resumeId).ifPresent(a -> analysisRepository.delete(a));
        jobReadinessRepository.findByResumeId(resumeId).ifPresent(j -> jobReadinessRepository.delete(j));

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));
        resume.setStatus(ResumeStatus.UPLOADED);
        resumeRepository.save(resume);

        log.info("Analysis deleted for resume id: {}", resumeId);
    }

    @SuppressWarnings("unchecked")
    private AnalysisResponse performAnalysis(Resume resume) {
        // Set status to ANALYZING
        resume.setStatus(ResumeStatus.ANALYZING);
        resumeRepository.save(resume);

        try {
            // Extract text from resume file
            String resumeText = textExtractor.extractText(resume.getFilePath(), resume.getFileType());

            if (resumeText.isBlank()) {
                resume.setStatus(ResumeStatus.FAILED);
                resumeRepository.save(resume);
                throw new BadRequestException("Could not extract text from the resume. The file may be empty or contain only images.");
            }

            // Build prompt and call Gemini API
            String prompt = promptBuilder.buildAnalysisPrompt(resumeText);
            String rawResponse = geminiService.generateContent(prompt, resume.getUser(), resume, AiFeature.ANALYSIS);

            // Parse the response
            Map<String, Object> analysisData = responseParser.parseAnalysisResponse(rawResponse);

            // Build and save ResumeAnalysis entity
            ResumeAnalysis analysis = ResumeAnalysis.builder()
                    .resume(resume)
                    .atsScore(responseParser.extractAtsScore(analysisData))
                    .summary(responseParser.extractString(analysisData, "summary"))
                    .strengths(responseParser.extractStringList(analysisData, "strengths"))
                    .weaknesses(responseParser.extractStringList(analysisData, "weaknesses"))
                    .missingSkills(responseParser.extractStringList(analysisData, "missingSkills"))
                    .keywords(responseParser.extractStringList(analysisData, "keywords"))
                    .grammarIssues(responseParser.extractStringList(analysisData, "grammarIssues"))
                    .formattingFeedback(responseParser.extractString(analysisData, "formattingFeedback"))
                    .sectionAnalysis(responseParser.extractSectionAnalysis(analysisData))
                    .suggestions(responseParser.extractStringList(analysisData, "suggestions"))
                    .scoreBreakdown(responseParser.extractScoreBreakdown(analysisData))
                    .rawAiResponse(rawResponse)
                    .analyzedAt(LocalDateTime.now())
                    .build();

            analysis = analysisRepository.save(analysis);

            // Extract and save Job Readiness Score
            Map<String, Object> jobReadinessData = responseParser.extractJobReadiness(analysisData);
            if (!jobReadinessData.isEmpty()) {
                Integer jrScore = 0;
                Object scoreObj = jobReadinessData.get("score");
                if (scoreObj instanceof Number) {
                    jrScore = ((Number) scoreObj).intValue();
                }

                List<String> jrStrengths = Collections.emptyList();
                Object strengthsObj = jobReadinessData.get("strengths");
                if (strengthsObj instanceof List) {
                    jrStrengths = (List<String>) strengthsObj;
                }

                List<String> jrMissingAreas = Collections.emptyList();
                Object missingObj = jobReadinessData.get("missingAreas");
                if (missingObj instanceof List) {
                    jrMissingAreas = (List<String>) missingObj;
                }

                String jrReason = "";
                Object reasonObj = jobReadinessData.get("reason");
                if (reasonObj instanceof String) {
                    jrReason = (String) reasonObj;
                }

                JobReadinessScore jobReadiness = JobReadinessScore.builder()
                        .resume(resume)
                        .score(jrScore)
                        .strengths(jrStrengths)
                        .missingAreas(jrMissingAreas)
                        .reason(jrReason)
                        .generatedAt(LocalDateTime.now())
                        .build();

                jobReadinessRepository.save(jobReadiness);
            }

            // Update resume status to ANALYZED
            resume.setStatus(ResumeStatus.ANALYZED);
            resumeRepository.save(resume);

            log.info("Resume analyzed successfully: resumeId={}, atsScore={}", resume.getId(), analysis.getAtsScore());

            return analysisMapper.toResponse(analysis);

        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            resume.setStatus(ResumeStatus.FAILED);
            resumeRepository.save(resume);
            log.error("Resume analysis failed: resumeId={}, error={}", resume.getId(), e.getMessage());
            throw new RuntimeException("Resume analysis failed: " + e.getMessage(), e);
        }
    }

    private Resume findResumeByIdAndUserId(Long resumeId, Long userId) {
        return resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));
    }
}
