package com.marketlenz.document.controller;

import com.marketlenz.document.entity.DocumentRecord;
import com.marketlenz.document.repo.DocumentRepository;
import com.marketlenz.document.event.DocumentUploadedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.util.*;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final S3Client s3;
    private final DocumentRepository repo;
    private final KafkaTemplate<String, DocumentUploadedEvent> kafka;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    private final String bucket;

    public DocumentController(S3Client s, DocumentRepository r, KafkaTemplate<String, DocumentUploadedEvent> k, org.springframework.jdbc.core.JdbcTemplate j, @Value("${minio.bucket}") String b) {
        s3 = s;
        repo = r;
        kafka = k;
        jdbc = j;
        bucket = b;
    }

    private UUID owner(Authentication a) {
        return UUID.fromString(a.getName());
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentRecord upload(@RequestParam UUID workspaceId, @RequestPart("file") MultipartFile file, Authentication a) throws Exception {
        Boolean owns = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM workspaces WHERE id=? AND owner_id=?)", Boolean.class, workspaceId, owner(a));
        if (!Boolean.TRUE.equals(owns))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Workspace not found");
        if (file.isEmpty() || file.getOriginalFilename() == null || !file.getOriginalFilename().toLowerCase().endsWith(".pdf"))
            throw new IllegalArgumentException("Upload a non-empty PDF file");
        try {
            s3.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
        } catch (S3Exception e) {
            s3.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
        }
        UUID id = UUID.randomUUID();
        String key = workspaceId + "/" + id + ".pdf";
        s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType("application/pdf").build(), software.amazon.awssdk.core.sync.RequestBody.fromBytes(file.getBytes()));
        DocumentRecord d = new DocumentRecord();
        d.setId(id);
        d.setOwnerId(owner(a));
        d.setWorkspaceId(workspaceId);
        d.setFileName(file.getOriginalFilename());
        d.setObjectKey(key);
        d.setStatus("PROCESSING");
        d = repo.save(d);
        kafka.send("document-uploaded", id.toString(), new DocumentUploadedEvent(id, owner(a), workspaceId, key, file.getOriginalFilename()));
        return d;
    }

    @GetMapping("/workspace/{workspaceId}")
    public List<DocumentRecord> list(@PathVariable UUID workspaceId, Authentication a) {
        return repo.findAllByOwnerIdAndWorkspaceId(owner(a), workspaceId);
    }
}
