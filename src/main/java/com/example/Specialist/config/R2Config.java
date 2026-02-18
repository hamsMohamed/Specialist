package com.example.Specialist.config;


import lombok.Data;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3AsyncClient;

import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.transfer.s3.S3TransferManager;
import software.amazon.awssdk.transfer.s3.S3TransferManager;


import javax.annotation.PostConstruct;
import java.net.URI;

@Configuration
@Slf4j
public class R2Config {

    @Value("${backblaze.b2.access-key}")
    private String accessKey;

    @Value("${backblaze.b2.secret-key}")
    private String secretKey;

    @Value("${backblaze.b2.bucket}")
    private String bucket;

    @Value("${backblaze.b2.endpoint}")
    private String endpoint;

    @Bean
    public S3AsyncClient s3AsyncClient() {
        if (accessKey == null || accessKey.isBlank()) {
            throw new IllegalStateException("Backblaze access-key is blank or null. Check application.yml");
        }

        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);

        return S3AsyncClient.builder()
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("us-east-005"))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .build())
                .build();
    }

    @Bean
    public S3TransferManager transferManager(S3AsyncClient s3AsyncClient) {
        return S3TransferManager.builder()
                .s3Client(s3AsyncClient)
                .build();
    }

    @PostConstruct
    public void logConfig() {
        log.info("Backblaze B2 Config loaded:");
        log.info("Access Key: {}", accessKey != null ? "exists (length: " + accessKey.length() + ")" : "NULL");
        log.info("Secret Key: {}", secretKey != null ? "exists" : "NULL");
        log.info("Bucket: {}", bucket);
        log.info("Endpoint: {}", endpoint);
    }
}