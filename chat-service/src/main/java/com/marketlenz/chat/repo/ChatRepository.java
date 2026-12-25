package com.marketlenz.chat.repo;

import com.marketlenz.chat.model.Chat;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.*;

public interface ChatRepository extends MongoRepository<Chat, String> {
    List<Chat> findAllByOwnerIdAndWorkspaceId(UUID ownerId, UUID workspaceId);

    Optional<Chat> findByIdAndOwnerId(String id, UUID ownerId);
}
