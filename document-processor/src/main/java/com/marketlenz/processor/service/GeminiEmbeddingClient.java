package com.marketlenz.processor.service;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;

import java.util.*;

@Component
public class GeminiEmbeddingClient {
    private final RestClient client;
    private final String model;

    public GeminiEmbeddingClient(@Value("${GEMINI_API_KEY:}") String key, @Value("${GEMINI_EMBEDDING_MODEL:gemini-embedding-001}") String model) {
        this.model = model;
        this.client = RestClient.builder().baseUrl("https://generativelanguage.googleapis.com/v1beta").defaultHeader("x-goog-api-key", key).build();
    }

    @SuppressWarnings("unchecked")
    public List<Double> embed(String text) {
        Map<String, Object> body = Map.of("model", "models/" + model, "content", Map.of("parts", List.of(Map.of("text", text))), "outputDimensionality", 3072);
        Map<?, ?> response = client.post().uri("/models/" + model + ":embedContent").body(body).retrieve().body(Map.class);
        Map<?, ?> emb = (Map<?, ?>) response.get("embedding");
        return (List<Double>) emb.get("values");
    }
}
