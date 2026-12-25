package com.marketlenz.workspace.repo;

import com.marketlenz.workspace.entity.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
    List<Workspace> findAllByOwnerId(UUID ownerId);

    Optional<Workspace> findByIdAndOwnerId(UUID id, UUID ownerId);
}
