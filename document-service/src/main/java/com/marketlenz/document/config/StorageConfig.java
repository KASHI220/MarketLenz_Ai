package com.marketlenz.document.config;

import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import software.amazon.awssdk.auth.credentials.*;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.*;
import software.amazon.awssdk.services.s3.model.*;

@Configuration
public class StorageConfig {
    @Bean
    S3Client s3Client(@Value("${minio.endpoint}") String endpoint, @Value("${minio.access-key}") String access, @Value("${minio.secret-key}") String secret) {
        return S3Client.builder().endpointOverride(java.net.URI.create(endpoint)).region(Region.US_EAST_1).credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(access, secret))).forcePathStyle(true).build();
    }
}
