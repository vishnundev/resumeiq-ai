package com.resumeiq.service.impl;

import com.resumeiq.ai.GeminiPromptBuilder;
import com.resumeiq.ai.GeminiResponseParser;
import com.resumeiq.ai.GeminiService;
import com.resumeiq.ai.TextExtractor;
import com.resumeiq.dto.enhancement.EnhancementResponse;
import com.resumeiq.entity.AiFeature;
import com.resumeiq.entity.EnhancementType;
import com.resumeiq.entity.Resume;
import com.resumeiq.entity.ResumeEnhancement;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.ResumeEnhancementRepository;
import com.resumeiq.repository.ResumeRepository;
import com.resumeiq.service.ResumeEnhancementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ResumeEnhancementServiceImpl implements ResumeEnhancementService {

    private static final Logger log = LoggerFactory.getLogger(ResumeEnhancementServiceImpl.class);

    private final ResumeRepository resumeRepository;
    private final ResumeEnhancementRepository enhancementRepository;
    private final GeminiService geminiService;
    private final GeminiPromptBuilder promptBuilder;
    private final GeminiResponseParser responseParser;
    private final TextExtractor textExtractor;

    public ResumeEnhancementServiceImpl(ResumeRepository resumeRepository,
                                         ResumeEnhancementRepository enhancementRepository,
                                         GeminiService geminiService,
                                         GeminiPromptBuilder promptBuilder,
                                         GeminiResponseParser responseParser,
                                         TextExtractor textExtractor) {
        this.resumeRepository = resumeRepository;
        this.enhancementRepository = enhancementRepository;
        this.geminiService = geminiService;
        this.promptBuilder = promptBuilder;
        this.responseParser = responseParser;
        this.textExtractor = textExtractor;
    }

    @Override
    @Transactional
    public EnhancementResponse enhanceResume(Long resumeId, String type, Long userId) {
        Resume resume = findResumeByIdAndUserId(resumeId, userId);
        EnhancementType enhancementType = EnhancementType.valueOf(type.toUpperCase());

        // Extract text from resume
        String resumeText = textExtractor.extractText(resume.getFilePath(), resume.getFileType());

        // Build prompt and call Gemini
        String prompt = promptBuilder.buildEnhancementPrompt(resumeText, type);
        String rawResponse = geminiService.generateContent(prompt, resume.getUser(), resume, AiFeature.ENHANCEMENT);

        // Parse response
        Map<String, String> enhancementData = responseParser.parseEnhancementResponse(rawResponse);

        String originalContent = enhancementData.getOrDefault("originalContent", "");
        String enhancedContent = enhancementData.getOrDefault("enhancedContent", rawResponse);

        // Check if enhancement of this type already exists, update it
        ResumeEnhancement enhancement = enhancementRepository
                .findByResumeIdAndEnhancementType(resumeId, enhancementType)
                .map(existing -> {
                    existing.setOriginalContent(originalContent);
                    existing.setEnhancedContent(enhancedContent);
                    existing.setGeneratedAt(LocalDateTime.now());
                    return existing;
                })
                .orElse(ResumeEnhancement.builder()
                        .resume(resume)
                        .enhancementType(enhancementType)
                        .originalContent(originalContent)
                        .enhancedContent(enhancedContent)
                        .generatedAt(LocalDateTime.now())
                        .build());

        enhancement = enhancementRepository.save(enhancement);

        log.info("Resume enhanced: resumeId={}, type={}", resumeId, type);

        return toResponse(enhancement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnhancementResponse> getEnhancements(Long resumeId, Long userId) {
        findResumeByIdAndUserId(resumeId, userId);

        return enhancementRepository.findAllByResumeId(resumeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EnhancementResponse getEnhancement(Long resumeId, String type, Long userId) {
        findResumeByIdAndUserId(resumeId, userId);
        EnhancementType enhancementType = EnhancementType.valueOf(type.toUpperCase());

        ResumeEnhancement enhancement = enhancementRepository
                .findByResumeIdAndEnhancementType(resumeId, enhancementType)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Enhancement not found for resume id: " + resumeId + " and type: " + type));

        return toResponse(enhancement);
    }

    private Resume findResumeByIdAndUserId(Long resumeId, Long userId) {
        return resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));
    }

    private EnhancementResponse toResponse(ResumeEnhancement enhancement) {
        return new EnhancementResponse(
                enhancement.getId(),
                enhancement.getResume().getId(),
                enhancement.getResume().getResumeTitle(),
                enhancement.getEnhancementType().name(),
                enhancement.getOriginalContent(),
                enhancement.getEnhancedContent(),
                enhancement.getGeneratedAt()
        );
    }
}
