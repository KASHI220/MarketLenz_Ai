package com.marketlenz.ai.controller;

import com.marketlenz.ai.service.GeminiClient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final JdbcTemplate jdbc;
    private final GeminiClient gemini;

    public AiController(JdbcTemplate j, GeminiClient g) {
        jdbc = j;
        gemini = g;
    }

    public record ChatRequest(UUID workspaceId, String question) {
    }

    public record ChatResponse(String answer, List<String> sources) {
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest req, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        Boolean owns = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM workspaces WHERE id=? AND owner_id=?)", Boolean.class, req.workspaceId(), userId);
        if (!Boolean.TRUE.equals(owns))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Workspace not found");
        List<Double> v = gemini.embed(req.question());
        String vector = "[" + String.join(",", v.stream().map(Object::toString).toList()) + "]";
        List<String> contexts = jdbc.query("SELECT content FROM document_chunks WHERE workspace_id=? ORDER BY embedding <=> CAST(? AS vector) LIMIT 5", (rs, n) -> rs.getString(1), req.workspaceId(), vector);
        if (contexts.isEmpty())
            return new ChatResponse("I couldn't find relevant information in the documents uploaded to this workspace.", List.of());
        String prompt = "Answer using only the context below. If the answer is not present, say so.\n\nCONTEXT:\n" + String.join("\n---\n", contexts) + "\n\nQUESTION: " + req.question();
        return new ChatResponse(gemini.generate(prompt), contexts);
    }
}
