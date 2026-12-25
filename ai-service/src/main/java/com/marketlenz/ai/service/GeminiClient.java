package com.marketlenz.ai.service;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;

import java.util.*;

@Component
public class GeminiClient {
    private final RestClient client;
    private final String model, embeddingModel;

    public GeminiClient(@Value("${GEMINI_API_KEY:}") String key, @Value("${GEMINI_MODEL:gemini-2.5-flash}") String model, @Value("${GEMINI_EMBEDDING_MODEL:gemini-embedding-001}") String embeddingModel) {
        this.model = model;
        this.embeddingModel = embeddingModel;
        client = RestClient.builder().baseUrl("https://generativelanguage.googleapis.com/v1beta").defaultHeader("x-goog-api-key", key).build();
    }

    @SuppressWarnings("unchecked")
    public List<Double> embed(String text) {
        Map<?, ?> r = client.post().uri("/models/" + embeddingModel + ":embedContent").body(Map.of("model", "models/" + embeddingModel, "content", Map.of("parts", List.of(Map.of("text", text))), "outputDimensionality", 3072)).retrieve().body(Map.class);
        return (List<Double>) ((Map<?, ?>) r.get("embedding")).get("values");
    }

    @SuppressWarnings("unchecked")
    public String generate(String prompt) {
        Map<?, ?> r = client.post().uri("/models/" + model + ":generateContent").body(Map.of("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))))).retrieve().body(Map.class);
        List<?> candidates = (List<?>) r.get("candidates");
        Map<?, ?> content = (Map<?, ?>) ((Map<?, ?>) candidates.get(0)).get("content");
        List<?> parts = (List<?>) content.get("parts");
        return String.valueOf(((Map<?, ?>) parts.get(0)).get("text"));
    }
}
