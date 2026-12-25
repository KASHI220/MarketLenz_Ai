package com.marketlenz.document.repo;

import com.marketlenz.document.entity.DocumentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface DocumentRepository extends JpaRepository<DocumentRecord, UUID> {
    List<DocumentRecord> findAllByOwnerIdAndWorkspaceId(UUID ownerId, UUID workspaceId);
}
