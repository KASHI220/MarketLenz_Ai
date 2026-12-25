package com.marketlenz.chat.model;

import java.time.Instant;
import java.util.UUID;

public class ChatMessage {
    private String id = UUID.randomUUID().toString();
    private String role;
    private String content;
    private Instant createdAt = Instant.now();

    public ChatMessage() {
    }

    public ChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
