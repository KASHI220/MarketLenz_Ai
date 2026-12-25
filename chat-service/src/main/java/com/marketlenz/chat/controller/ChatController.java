package com.marketlenz.chat.controller;

import com.marketlenz.chat.model.*;
import com.marketlenz.chat.repo.ChatRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/chats")
public class ChatController {
    private final ChatRepository repo;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    public ChatController(ChatRepository r, org.springframework.jdbc.core.JdbcTemplate j) {
        repo = r;
        jdbc = j;
    }

    private void ensureWorkspace(UUID workspaceId, UUID userId) {
        Boolean owns = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM workspaces WHERE id=? AND owner_id=?)", Boolean.class, workspaceId, userId);
        if (!Boolean.TRUE.equals(owns))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Workspace not found");
    }

    private UUID owner(Authentication a) {
        return UUID.fromString(a.getName());
    }

    public record CreateChat(UUID workspaceId, String title) {
    }

    public record AddMessage(String role, String content) {
    }

    @PostMapping
    public Chat create(@RequestBody CreateChat r, Authentication a) {
        ensureWorkspace(r.workspaceId(), owner(a));
        Chat c = new Chat();
        c.setOwnerId(owner(a));
        c.setWorkspaceId(r.workspaceId());
        c.setTitle(r.title() == null ? "New chat" : r.title());
        return repo.save(c);
    }

    @GetMapping("/workspace/{workspaceId}")
    public List<Chat> list(@PathVariable UUID workspaceId, Authentication a) {
        ensureWorkspace(workspaceId, owner(a));
        return repo.findAllByOwnerIdAndWorkspaceId(owner(a), workspaceId);
    }

    @PostMapping("/{chatId}/messages")
    public Chat add(@PathVariable String chatId, @RequestBody AddMessage r, Authentication a) {
        Chat c = repo.findByIdAndOwnerId(chatId, owner(a)).orElseThrow(() -> new NoSuchElementException("Chat not found"));
        c.addMessage(new ChatMessage(r.role(), r.content()));
        return repo.save(c);
    }

    @GetMapping("/{chatId}")
    public Chat get(@PathVariable String chatId, Authentication a) {
        return repo.findByIdAndOwnerId(chatId, owner(a)).orElseThrow(() -> new NoSuchElementException("Chat not found"));
    }
}
