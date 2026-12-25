package com.marketlenz.chat.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.*;

@Document("chats")
public class Chat {
    @Id
    private String id;
    private UUID ownerId;
    private UUID workspaceId;
    private String title;
    private Instant createdAt = Instant.now();
    private List<ChatMessage> messages = new ArrayList<>();

    public String getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID v) {
        ownerId = v;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(UUID v) {
        workspaceId = v;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String v) {
        title = v;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void addMessage(ChatMessage m) {
        messages.add(m);
    }
}
