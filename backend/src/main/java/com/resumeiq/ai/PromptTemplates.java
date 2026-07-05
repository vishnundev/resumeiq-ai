package com.resumeiq.ai;

public final class PromptTemplates {

    private PromptTemplates() {}

    public static final String RESUME_ANALYSIS_PROMPT = """
            You are an expert resume analyst and ATS (Applicant Tracking System) specialist. Analyze the following resume text thoroughly and return a comprehensive analysis in STRICT JSON format.
            
            Resume Text:
            ---
            %s
            ---
            
            Return ONLY a valid JSON object with the following structure (no markdown, no code blocks, just pure JSON):
            {
                "atsScore": <integer 0-100>,
                "summary": "<2-3 sentence professional summary of the resume>",
                "strengths": ["<strength 1>", "<strength 2>", ...],
                "weaknesses": ["<weakness 1>", "<weakness 2>", ...],
                "missingSkills": ["<skill 1>", "<skill 2>", ...],
                "keywords": ["<keyword 1>", "<keyword 2>", ...],
                "grammarIssues": ["<issue 1>", "<issue 2>", ...],
                "formattingFeedback": "<detailed formatting feedback>",
                "sectionAnalysis": [
                    {"section": "<section name>", "score": <0-100>, "feedback": "<feedback>"},
                    ...
                ],
                "suggestions": ["<suggestion 1>", "<suggestion 2>", ...],
                "scoreBreakdown": {
                    "content": <0-100>,
                    "formatting": <0-100>,
                    "keywords": <0-100>,
                    "experience": <0-100>,
                    "education": <0-100>,
                    "skills": <0-100>
                },
                "jobReadiness": {
                    "score": <integer 0-100>,
                    "strengths": ["<strength 1>", "<strength 2>", ...],
                    "missingAreas": ["<area 1>", "<area 2>", ...],
                    "reason": "<detailed reasoning for the score>"
                }
            }
            
            Ensure all arrays have at least 3 items. The atsScore should reflect real-world ATS compatibility. Be specific and actionable in all feedback.
            """;

    public static final String ENHANCEMENT_SUMMARY_PROMPT = """
            You are an expert resume writer. Enhance the following resume summary/profile section to be more impactful, professional, and ATS-friendly.
            
            Original Resume Text:
            ---
            %s
            ---
            
            Return ONLY a valid JSON object (no markdown, no code blocks, just pure JSON):
            {
                "originalContent": "<the original summary section you identified>",
                "enhancedContent": "<your professionally rewritten summary section>"
            }
            
            The enhanced content should:
            - Be concise yet impactful (3-5 sentences)
            - Include relevant industry keywords
            - Quantify achievements where possible
            - Use strong action verbs
            - Be ATS-optimized
            """;

    public static final String ENHANCEMENT_PROJECTS_PROMPT = """
            You are an expert resume writer. Enhance the project descriptions in the following resume to be more impactful and detailed.
            
            Original Resume Text:
            ---
            %s
            ---
            
            Return ONLY a valid JSON object (no markdown, no code blocks, just pure JSON):
            {
                "originalContent": "<the original projects section you identified>",
                "enhancedContent": "<your professionally rewritten projects section>"
            }
            
            The enhanced content should:
            - Use the STAR method (Situation, Task, Action, Result)
            - Include technical details and technologies used
            - Quantify impact with metrics where possible
            - Use strong action verbs
            - Be well-structured and ATS-friendly
            """;

    public static final String ENHANCEMENT_SKILLS_PROMPT = """
            You are an expert resume writer. Enhance and organize the skills section of the following resume.
            
            Original Resume Text:
            ---
            %s
            ---
            
            Return ONLY a valid JSON object (no markdown, no code blocks, just pure JSON):
            {
                "originalContent": "<the original skills section you identified>",
                "enhancedContent": "<your professionally reorganized and enhanced skills section>"
            }
            
            The enhanced content should:
            - Categorize skills (e.g., Programming Languages, Frameworks, Tools, Soft Skills)
            - Add relevant skills that are commonly expected but missing
            - Remove outdated or irrelevant skills
            - Prioritize in-demand skills
            - Be ATS-optimized with proper keyword placement
            """;

    public static final String INTERVIEW_PREP_PROMPT = """
            You are an expert interview coach. Based on the following resume, generate interview preparation questions and tips at %s difficulty level.
            
            Resume Text:
            ---
            %s
            ---
            
            Return ONLY a valid JSON object (no markdown, no code blocks, just pure JSON):
            {
                "hrQuestions": [
                    {"question": "<question>", "sampleAnswer": "<detailed sample answer>", "tip": "<tip for answering>"},
                    ...
                ],
                "technicalQuestions": [
                    {"question": "<question>", "sampleAnswer": "<detailed sample answer>", "tip": "<tip for answering>"},
                    ...
                ],
                "projectQuestions": [
                    {"question": "<question>", "sampleAnswer": "<detailed sample answer>", "tip": "<tip for answering>"},
                    ...
                ],
                "tips": ["<general interview tip 1>", "<general interview tip 2>", ...]
            }
            
            Requirements:
            - Generate at least 5 questions per category
            - Questions should be based on the resume content (skills, projects, experience)
            - %s difficulty: %s
            - Sample answers should be detailed and professional
            - Tips should be actionable and specific
            """;

    public static String getInterviewDifficultyGuidance(String difficulty) {
        return switch (difficulty.toUpperCase()) {
            case "EASY" -> "Focus on basic concepts, introductory questions, and common behavioral questions. Suitable for entry-level positions.";
            case "MEDIUM" -> "Include scenario-based questions, moderate technical depth, and situational behavioral questions. Suitable for mid-level positions.";
            case "HARD" -> "Include complex system design questions, deep technical challenges, advanced problem-solving, and leadership scenarios. Suitable for senior positions.";
            default -> "Include a mix of behavioral, technical, and project-based questions at a moderate level.";
        };
    }
}
