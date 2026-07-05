package com.resumeiq.service.impl;

import com.resumeiq.ai.GeminiPromptBuilder;
import com.resumeiq.ai.GeminiResponseParser;
import com.resumeiq.ai.GeminiService;
import com.resumeiq.ai.TextExtractor;
import com.resumeiq.dto.interview.InterviewPrepResponse;
import com.resumeiq.entity.AiFeature;
import com.resumeiq.entity.Difficulty;
import com.resumeiq.entity.InterviewPrep;
import com.resumeiq.entity.Resume;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.InterviewPrepRepository;
import com.resumeiq.repository.ResumeRepository;
import com.resumeiq.service.InterviewPrepService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class InterviewPrepServiceImpl implements InterviewPrepService {

    private static final Logger log = LoggerFactory.getLogger(InterviewPrepServiceImpl.class);

    private final ResumeRepository resumeRepository;
    private final InterviewPrepRepository interviewPrepRepository;
    private final GeminiService geminiService;
    private final GeminiPromptBuilder promptBuilder;
    private final GeminiResponseParser responseParser;
    private final TextExtractor textExtractor;

    public InterviewPrepServiceImpl(ResumeRepository resumeRepository,
                                     InterviewPrepRepository interviewPrepRepository,
                                     GeminiService geminiService,
                                     GeminiPromptBuilder promptBuilder,
                                     GeminiResponseParser responseParser,
                                     TextExtractor textExtractor) {
        this.resumeRepository = resumeRepository;
        this.interviewPrepRepository = interviewPrepRepository;
        this.geminiService = geminiService;
        this.promptBuilder = promptBuilder;
        this.responseParser = responseParser;
        this.textExtractor = textExtractor;
    }

    @Override
    @Transactional
    public InterviewPrepResponse generateInterviewPrep(Long resumeId, String difficulty, Long userId) {
        Resume resume = findResumeByIdAndUserId(resumeId, userId);
        Difficulty difficultyLevel = Difficulty.valueOf(difficulty.toUpperCase());

        // Extract text from resume
        String resumeText = textExtractor.extractText(resume.getFilePath(), resume.getFileType());

        // Build prompt and call Gemini
        String prompt = promptBuilder.buildInterviewPrepPrompt(resumeText, difficulty);
        String rawResponse = geminiService.generateContent(prompt, resume.getUser(), resume, AiFeature.INTERVIEW_PREP);

        // Parse response
        Map<String, Object> prepData = responseParser.parseInterviewPrepResponse(rawResponse);

        List<Map<String, Object>> hrQuestions = responseParser.extractQuestionList(prepData, "hrQuestions");
        List<Map<String, Object>> technicalQuestions = responseParser.extractQuestionList(prepData, "technicalQuestions");
        List<Map<String, Object>> projectQuestions = responseParser.extractQuestionList(prepData, "projectQuestions");
        List<String> tips = responseParser.extractStringList(prepData, "tips");

        // Upsert — update if same resume+difficulty exists
        InterviewPrep prep = interviewPrepRepository
                .findByResumeIdAndDifficulty(resumeId, difficultyLevel)
                .map(existing -> {
                    existing.setHrQuestions(hrQuestions);
                    existing.setTechnicalQuestions(technicalQuestions);
                    existing.setProjectQuestions(projectQuestions);
                    existing.setTips(tips);
                    existing.setGeneratedAt(LocalDateTime.now());
                    return existing;
                })
                .orElse(InterviewPrep.builder()
                        .resume(resume)
                        .difficulty(difficultyLevel)
                        .hrQuestions(hrQuestions)
                        .technicalQuestions(technicalQuestions)
                        .projectQuestions(projectQuestions)
                        .tips(tips)
                        .generatedAt(LocalDateTime.now())
                        .build());

        prep = interviewPrepRepository.save(prep);

        log.info("Interview prep generated: resumeId={}, difficulty={}", resumeId, difficulty);

        return toResponse(prep);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewPrepResponse> getInterviewPrep(Long resumeId, Long userId) {
        findResumeByIdAndUserId(resumeId, userId);

        return interviewPrepRepository.findByResumeId(resumeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewPrepResponse getInterviewPrepByDifficulty(Long resumeId, String difficulty, Long userId) {
        findResumeByIdAndUserId(resumeId, userId);
        Difficulty difficultyLevel = Difficulty.valueOf(difficulty.toUpperCase());

        InterviewPrep prep = interviewPrepRepository
                .findByResumeIdAndDifficulty(resumeId, difficultyLevel)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Interview prep not found for resume id: " + resumeId + " and difficulty: " + difficulty));

        return toResponse(prep);
    }

    private Resume findResumeByIdAndUserId(Long resumeId, Long userId) {
        return resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));
    }

    private InterviewPrepResponse toResponse(InterviewPrep prep) {
        return new InterviewPrepResponse(
                prep.getId(),
                prep.getResume().getId(),
                prep.getResume().getResumeTitle(),
                prep.getDifficulty().name(),
                prep.getHrQuestions(),
                prep.getTechnicalQuestions(),
                prep.getProjectQuestions(),
                prep.getTips(),
                prep.getGeneratedAt()
        );
    }
}
