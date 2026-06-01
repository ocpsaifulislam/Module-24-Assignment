package com.example.cvevaluator.service;

import com.example.cvevaluator.config.GeminiProperties;
import com.example.cvevaluator.exception.InvalidCvImageException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import static org.junit.jupiter.api.Assertions.assertThrows;

class GeminiCvEvaluationServiceTest {

    private final GeminiCvEvaluationService service = new GeminiCvEvaluationService(
            WebClient.builder().build(),
            new ObjectMapper(),
            new GeminiProperties("test-key", "test-model", "http://localhost")
    );

    @Test
    void evaluateRejectsEmptyFile() {
        MockMultipartFile image = new MockMultipartFile("image", "cv.png", "image/png", new byte[0]);

        assertThrows(InvalidCvImageException.class, () -> service.evaluate(image));
    }

    @Test
    void evaluateRejectsNonImageFile() {
        MockMultipartFile image = new MockMultipartFile("image", "cv.txt", "text/plain", "hello".getBytes());

        assertThrows(InvalidCvImageException.class, () -> service.evaluate(image));
    }
}
