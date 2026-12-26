package com.marketlenz.processor.service;

import com.marketlenz.processor.event.DocumentUploadedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.*;
import java.util.*;

@Component
public class DocumentProcessor {
    private final S3Client s3;
    private final JdbcTemplate jdbc;
    private final GeminiEmbeddingClient embeddings;
    private final String bucket;

    public DocumentProcessor(JdbcTemplate j, GeminiEmbeddingClient e, @Value("${MINIO_ENDPOINT:http://localhost:9000}") String endpoint, @Value("${MINIO_ROOT_USER:marketlenz}") String access, @Value("${MINIO_ROOT_PASSWORD:change_me_minio}") String secret, @Value("${MINIO_BUCKET:marketlenz-documents}") String bucket) {
        jdbc = j;
        embeddings = e;
        this.bucket = bucket;
        s3 = S3Client.builder().endpointOverride(java.net.URI.create(endpoint)).region(software.amazon.awssdk.regions.Region.US_EAST_1).credentialsProvider(software.amazon.awssdk.auth.credentials.StaticCredentialsProvider.create(software.amazon.awssdk.auth.credentials.AwsBasicCredentials.create(access, secret))).forcePathStyle(true).build();
    }

    @KafkaListener(topics = "document-uploaded")
    public void process(DocumentUploadedEvent event) throws Exception {
        try (InputStream in = s3.getObject(GetObjectRequest.builder().bucket(bucket).key(event.objectKey()).build()); var pdf = Loader.loadPDF(in.readAllBytes())) {
            String text = new PDFTextStripper().getText(pdf);
            List<String> chunks = chunk(text, 1800);
            for (int i = 0; i < chunks.size(); i++) {
                String chunk = chunks.get(i);
                List<Double> vector = embeddings.embed(chunk);
                String vectorText = "[" + String.join(",", vector.stream().map(Object::toString).toList()) + "]";
                jdbc.update("INSERT INTO document_chunks(workspace_id,document_id,chunk_index,content,embedding) VALUES (?,?,?,?,CAST(? AS vector))", event.workspaceId(), event.documentId(), i, chunk, vectorText);
            }
        }
    }

    private List<String> chunk(String text, int size) {
        List<String> out = new ArrayList<>();
        String clean = text.replaceAll("\\s+", " ").trim();
        for (int i = 0; i < clean.length(); i += size) {
            String part = clean.substring(i, Math.min(i + size, clean.length())).trim();
            if (!part.isBlank()) out.add(part);
        }
        return out;
    }
}
