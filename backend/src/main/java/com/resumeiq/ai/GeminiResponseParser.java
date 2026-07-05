package com.resumeiq.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GeminiResponseParser {

    private static final Logger log = LoggerFactory.getLogger(GeminiResponseParser.class);

    private final ObjectMapper objectMapper;

    public GeminiResponseParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> parseAnalysisResponse(String rawResponse) {
        try {
            String jsonContent = extractJsonFromResponse(rawResponse);
            return objectMapper.readValue(jsonContent, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("Failed to parse analysis response: {}", e.getMessage());
            return buildFallbackAnalysis(rawResponse);
        }
    }

    public Map<String, String> parseEnhancementResponse(String rawResponse) {
        try {
            String jsonContent = extractJsonFromResponse(rawResponse);
            return objectMapper.readValue(jsonContent, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            log.error("Failed to parse enhancement response: {}", e.getMessage());
            Map<String, String> fallback = new HashMap<>();
            fallback.put("originalContent", "Unable to extract original content");
            fallback.put("enhancedContent", rawResponse);
            return fallback;
        }
    }

    public Map<String, Object> parseInterviewPrepResponse(String rawResponse) {
        try {
            String jsonContent = extractJsonFromResponse(rawResponse);
            return objectMapper.readValue(jsonContent, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("Failed to parse interview prep response: {}", e.getMessage());
            return buildFallbackInterviewPrep(rawResponse);
        }
    }

    private String extractJsonFromResponse(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            throw new IllegalArgumentException("Empty AI response");
        }

        String trimmed = rawResponse.trim();

        // Remove markdown code blocks if present
        if (trimmed.startsWith("```json")) {
            trimmed = trimmed.substring(7);
        } else if (trimmed.startsWith("```")) {
            trimmed = trimmed.substring(3);
        }

        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.length() - 3);
        }

        trimmed = trimmed.trim();

        // Validate it's valid JSON
        try {
            objectMapper.readTree(trimmed);
        } catch (Exception e) {
            // Try to find JSON object in the response
            int startBrace = trimmed.indexOf('{');
            int endBrace = trimmed.lastIndexOf('}');
            if (startBrace >= 0 && endBrace > startBrace) {
                trimmed = trimmed.substring(startBrace, endBrace + 1);
                // Validate the extracted JSON
                try {
                    objectMapper.readTree(trimmed);
                } catch (Exception ex) {
                    throw new IllegalArgumentException("Could not extract valid JSON from AI response", ex);
                }
            } else {
                throw new IllegalArgumentException("No JSON object found in AI response");
            }
        }

        return trimmed;
    }

    @SuppressWarnings("unchecked")
    public Integer extractAtsScore(Map<String, Object> analysisData) {
        Object score = analysisData.get("atsScore");
        if (score instanceof Integer) return (Integer) score;
        if (score instanceof Number) return ((Number) score).intValue();
        return 0;
    }

    @SuppressWarnings("unchecked")
    public List<String> extractStringList(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value instanceof List) {
            return (List<String>) value;
        }
        return Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    public String extractString(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value instanceof String) return (String) value;
        if (value != null) return value.toString();
        return "";
    }

    @SuppressWarnings("unchecked")
    public Map<String, Integer> extractScoreBreakdown(Map<String, Object> data) {
        Object breakdown = data.get("scoreBreakdown");
        if (breakdown instanceof Map) {
            Map<String, Object> raw = (Map<String, Object>) breakdown;
            Map<String, Integer> result = new HashMap<>();
            for (Map.Entry<String, Object> entry : raw.entrySet()) {
                if (entry.getValue() instanceof Number) {
                    result.put(entry.getKey(), ((Number) entry.getValue()).intValue());
                }
            }
            return result;
        }
        return Collections.emptyMap();
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> extractSectionAnalysis(Map<String, Object> data) {
        Object sections = data.get("sectionAnalysis");
        if (sections instanceof List) {
            return (List<Map<String, Object>>) sections;
        }
        return Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> extractJobReadiness(Map<String, Object> data) {
        Object jr = data.get("jobReadiness");
        if (jr instanceof Map) {
            return (Map<String, Object>) jr;
        }
        return Collections.emptyMap();
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> extractQuestionList(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value instanceof List) {
            return (List<Map<String, Object>>) value;
        }
        return Collections.emptyList();
    }

    private Map<String, Object> buildFallbackAnalysis(String rawResponse) {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("atsScore", 0);
        fallback.put("summary", "Analysis could not be parsed. Raw response retained for review.");
        fallback.put("strengths", Collections.emptyList());
        fallback.put("weaknesses", List.of("AI response parsing failed — please re-analyze"));
        fallback.put("missingSkills", Collections.emptyList());
        fallback.put("keywords", Collections.emptyList());
        fallback.put("grammarIssues", Collections.emptyList());
        fallback.put("formattingFeedback", "");
        fallback.put("sectionAnalysis", Collections.emptyList());
        fallback.put("suggestions", List.of("Re-run the analysis for accurate results"));
        fallback.put("scoreBreakdown", Collections.emptyMap());
        return fallback;
    }

    private Map<String, Object> buildFallbackInterviewPrep(String rawResponse) {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("hrQuestions", Collections.emptyList());
        fallback.put("technicalQuestions", Collections.emptyList());
        fallback.put("projectQuestions", Collections.emptyList());
        fallback.put("tips", List.of("AI response parsing failed — please regenerate"));
        return fallback;
    }
}
