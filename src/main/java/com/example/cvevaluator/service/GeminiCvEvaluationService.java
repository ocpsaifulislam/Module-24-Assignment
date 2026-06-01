package com.example.cvevaluator.service;

import com.example.cvevaluator.config.GeminiProperties;
import com.example.cvevaluator.dto.CvEvaluationResponse;
import com.example.cvevaluator.exception.AiEvaluationException;
import com.example.cvevaluator.exception.InvalidCvImageException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class GeminiCvEvaluationService implements CvEvaluationService {

    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
            MediaType.IMAGE_JPEG_VALUE,
            MediaType.IMAGE_PNG_VALUE,
            "image/webp"
    );

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final GeminiProperties geminiProperties;

    public GeminiCvEvaluationService(WebClient webClient, ObjectMapper objectMapper, GeminiProperties geminiProperties) {
        this.webClient = webClient;
        this.objectMapper = objectMapper;
        this.geminiProperties = geminiProperties;
    }

    @Override
    public CvEvaluationResponse evaluate(MultipartFile image) {
        validateImage(image);

        try {
            String base64Image = Base64.getEncoder().encodeToString(image.getBytes());
            String aiResponse = callGemini(image.getContentType(), base64Image);
            String json = extractJson(aiResponse);
            return objectMapper.readValue(json, CvEvaluationResponse.class);
        } catch (IOException exception) {
            throw new AiEvaluationException("Could not process the AI response.", exception);
        }
    }

    private void validateImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new InvalidCvImageException("A CV image file is required.");
        }

        String contentType = image.getContentType();
        if (!StringUtils.hasText(contentType) || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new InvalidCvImageException("Only JPG, PNG, or WEBP CV images are allowed.");
        }

        if (!StringUtils.hasText(geminiProperties.apiKey())) {
            throw new AiEvaluationException("GEMINI_API_KEY is not configured.");
        }
    }

    private String callGemini(String mimeType, String base64Image) {
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(
                                Map.of("text", CvEvaluationPrompt.TEXT),
                                Map.of("inline_data", Map.of(
                                        "mime_type", mimeType,
                                        "data", base64Image
                                ))
                        )
                )),
                "generationConfig", Map.of(
                        "temperature", 0,
                        "responseMimeType", "application/json"
                )
        );

        try {
            String response = webClient.post()
                    .uri("%s/%s:generateContent?key=%s".formatted(
                            geminiProperties.baseUrl(),
                            geminiProperties.model(),
                            geminiProperties.apiKey()
                    ))
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            JsonNode textNode = root.at("/candidates/0/content/parts/0/text");
            if (textNode.isMissingNode() || !StringUtils.hasText(textNode.asText())) {
                throw new AiEvaluationException("AI service returned an empty evaluation.");
            }
            return textNode.asText();
        } catch (AiEvaluationException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new AiEvaluationException("AI service failed to evaluate the CV image.", exception);
        }
    }

    private String extractJson(String aiResponse) {
        String trimmed = aiResponse.trim();

        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```(?:json)?\\s*", "")
                    .replaceFirst("\\s*```$", "")
                    .trim();
        }

        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start < 0 || end < start) {
            throw new AiEvaluationException("AI response did not contain valid JSON.");
        }

        return trimmed.substring(start, end + 1);
    }
}
