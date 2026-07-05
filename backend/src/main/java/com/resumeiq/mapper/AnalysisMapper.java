package com.resumeiq.mapper;

import com.resumeiq.dto.analysis.AnalysisResponse;
import com.resumeiq.entity.ResumeAnalysis;
import org.springframework.stereotype.Component;

@Component
public class AnalysisMapper {

    public AnalysisResponse toResponse(ResumeAnalysis analysis) {
        return new AnalysisResponse(
                analysis.getId(),
                analysis.getResume().getId(),
                analysis.getResume().getResumeTitle(),
                analysis.getAtsScore(),
                analysis.getSummary(),
                analysis.getStrengths(),
                analysis.getWeaknesses(),
                analysis.getMissingSkills(),
                analysis.getKeywords(),
                analysis.getGrammarIssues(),
                analysis.getFormattingFeedback(),
                analysis.getSectionAnalysis(),
                analysis.getSuggestions(),
                analysis.getScoreBreakdown(),
                analysis.getAnalyzedAt()
        );
    }
}
