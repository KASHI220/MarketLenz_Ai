package com.marketlenz.processor.event;

import java.util.UUID;

public record DocumentUploadedEvent(UUID documentId, UUID ownerId, UUID workspaceId, String objectKey,
                                    String fileName) {
}