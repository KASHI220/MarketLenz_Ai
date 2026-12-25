package com.marketlenz.workspace.controller;

import com.marketlenz.workspace.entity.Workspace;
import com.marketlenz.workspace.repo.WorkspaceRepository;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/workspaces")
public class WorkspaceController {
    private final WorkspaceRepository repo;

    public WorkspaceController(WorkspaceRepository r) {
        repo = r;
    }

    public record CreateRequest(@NotBlank String name, String description) {
    }

    private UUID owner(Authentication a) {
        return UUID.fromString(a.getName());
    }

    @GetMapping
    public List<Workspace> list(Authentication a) {
        return repo.findAllByOwnerId(owner(a));
    }

    @PostMapping
    public Workspace create(@RequestBody CreateRequest r, Authentication a) {
        Workspace w = new Workspace();
        w.setOwnerId(owner(a));
        w.setName(r.name());
        w.setDescription(r.description());
        return repo.save(w);
    }

    @GetMapping("/{id}")
    public Workspace get(@PathVariable UUID id, Authentication a) {
        return repo.findByIdAndOwnerId(id, owner(a)).orElseThrow(() -> new NoSuchElementException("Workspace not found"));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id, Authentication a) {
        Workspace w = repo.findByIdAndOwnerId(id, owner(a)).orElseThrow(() -> new NoSuchElementException("Workspace not found"));
        repo.delete(w);
    }
}
