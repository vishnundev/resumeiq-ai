package com.resumeiq.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.resumeiq.entity.AiFeature;
import com.resumeiq.entity.AiUsage;
import com.resumeiq.entity.Resume;
import com.resumeiq.entity.User;
import com.resumeiq.repository.AiUsageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final AiUsageRepository aiUsageRepository;

    @Value("${app.gemini.api-key}")
    private String apiKey;

    @Value("${app.gemini.model}")
    private String model;

    @Value("${app.gemini.api-url}")
    private String apiUrl;

    @Value("${app.gemini.max-retries:3}")
    private int maxRetries;

    @Value("${app.gemini.initial-retry-delay-ms:5000}")
    private long initialRetryDelayMs;

    public GeminiService(WebClient.Builder webClientBuilder,
                         ObjectMapper objectMapper,
                         AiUsageRepository aiUsageRepository) {
        this.webClient = webClientBuilder
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .build();
        this.objectMapper = objectMapper;
        this.aiUsageRepository = aiUsageRepository;
    }

    public String generateContent(String prompt, User user, Resume resume, AiFeature feature) {
        long startTime = System.currentTimeMillis();
        long retryDelayMs = initialRetryDelayMs;

        if (apiKey == null || apiKey.isBlank()) {
            throw new RuntimeException(
                    "Gemini API key is not configured. Set the GEMINI_API_KEY environment variable.");
        }

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                String url = String.format("%s/%s:generateContent?key=%s", apiUrl, model, apiKey);

                // Build request body
                ObjectNode requestBody = objectMapper.createObjectNode();
                ArrayNode contents = requestBody.putArray("contents");
                ObjectNode content = contents.addObject();
                ArrayNode parts = content.putArray("parts");
                ObjectNode part = parts.addObject();
                part.put("text", prompt);

                // Add generation config for JSON response
                ObjectNode generationConfig = requestBody.putObject("generationConfig");
                generationConfig.put("temperature", 0.7);
                generationConfig.put("maxOutputTokens", 8192);

                String requestJson = objectMapper.writeValueAsString(requestBody);

                String responseBody = webClient.post()
                        .uri(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(requestJson)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();

                String textContent = extractTextFromGeminiResponse(responseBody);
                long processingTime = System.currentTimeMillis() - startTime;

                // Extract token count from response metadata
                int tokensUsed = extractTokenCount(responseBody);

                // Log AI usage
                logAiUsage(user, resume, feature, tokensUsed, processingTime);

                log.info("Gemini API call completed: feature={}, tokens={}, timeMs={}, resumeId={}",
                        feature, tokensUsed, processingTime, resume.getId());

                return textContent;

            } catch (WebClientResponseException.TooManyRequests e) {
                log.warn("Gemini API rate limited (attempt {}/{}): waiting {}ms before retry. Response: {}",
                        attempt, maxRetries, retryDelayMs, e.getResponseBodyAsString());
                if (attempt == maxRetries) {
                    long processingTime = System.currentTimeMillis() - startTime;
                    log.error("Gemini API rate limit exceeded after {} retries: feature={}, timeMs={}",
                            maxRetries, feature, processingTime);
                    throw new RuntimeException(
                            "AI service is temporarily unavailable due to rate limiting. Please wait a minute and try again.", e);
                }
                try {
                    Thread.sleep(retryDelayMs);
                    retryDelayMs *= 2; // Exponential backoff
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Retry interrupted", ie);
                }
            } catch (WebClientResponseException e) {
                long processingTime = System.currentTimeMillis() - startTime;
                log.error("Gemini API HTTP error: status={}, feature={}, timeMs={}, response={}",
                        e.getStatusCode(), feature, processingTime, e.getResponseBodyAsString());
                throw new RuntimeException(
                        "Gemini API error (HTTP " + e.getStatusCode().value() + "): " + e.getResponseBodyAsString(), e);
            } catch (Exception e) {
                long processingTime = System.currentTimeMillis() - startTime;
                log.error("Gemini API call failed: feature={}, timeMs={}, error={}",
                        feature, processingTime, e.getMessage());
                throw new RuntimeException("Gemini API call failed: " + e.getMessage(), e);
            }
        }

        // Should not reach here, but just in case
        throw new RuntimeException("AI service is temporarily unavailable. Please try again later.");
    }

    private String extractTextFromGeminiResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode candidates = root.get("candidates");

            if (candidates != null && candidates.isArray() && !candidates.isEmpty()) {
                JsonNode firstCandidate = candidates.get(0);
                JsonNode content = firstCandidate.get("content");

                if (content != null) {
                    JsonNode parts = content.get("parts");
                    if (parts != null && parts.isArray() && !parts.isEmpty()) {
                        JsonNode text = parts.get(0).get("text");
                        if (text != null) {
                            return text.asText();
                        }
                    }
                }
            }

            throw new RuntimeException("Invalid Gemini API response structure");
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gemini API response: " + e.getMessage(), e);
        }
    }

    private int extractTokenCount(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode usageMetadata = root.get("usageMetadata");

            if (usageMetadata != null) {
                JsonNode totalTokens = usageMetadata.get("totalTokenCount");
                if (totalTokens != null) {
                    return totalTokens.asInt();
                }
            }
        } catch (Exception e) {
            log.warn("Could not extract token count from response: {}", e.getMessage());
        }
        return 0;
    }

    private void logAiUsage(User user, Resume resume, AiFeature feature, int tokensUsed, long processingTimeMs) {
        try {
            AiUsage usage = AiUsage.builder()
                    .user(user)
                    .resume(resume)
                    .feature(feature)
                    .tokensUsed(tokensUsed)
                    .processingTimeMs(processingTimeMs)
                    .build();
            aiUsageRepository.save(usage);
        } catch (Exception e) {
            log.error("Failed to log AI usage: {}", e.getMessage());
        }
    }
}
