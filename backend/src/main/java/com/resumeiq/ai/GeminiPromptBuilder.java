package com.resumeiq.ai;

import org.springframework.stereotype.Component;

@Component
public class GeminiPromptBuilder {

    public String buildAnalysisPrompt(String resumeText) {
        return String.format(PromptTemplates.RESUME_ANALYSIS_PROMPT, resumeText);
    }

    public String buildEnhancementPrompt(String resumeText, String enhancementType) {
        return switch (enhancementType.toUpperCase()) {
            case "SUMMARY" -> String.format(PromptTemplates.ENHANCEMENT_SUMMARY_PROMPT, resumeText);
            case "PROJECTS" -> String.format(PromptTemplates.ENHANCEMENT_PROJECTS_PROMPT, resumeText);
            case "SKILLS" -> String.format(PromptTemplates.ENHANCEMENT_SKILLS_PROMPT, resumeText);
            default -> throw new IllegalArgumentException("Unknown enhancement type: " + enhancementType);
        };
    }

    public String buildInterviewPrepPrompt(String resumeText, String difficulty) {
        String guidance = PromptTemplates.getInterviewDifficultyGuidance(difficulty);
        return String.format(PromptTemplates.INTERVIEW_PREP_PROMPT,
                difficulty.toUpperCase(), resumeText, difficulty.toUpperCase(), guidance);
    }
}
