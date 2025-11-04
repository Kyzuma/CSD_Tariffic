package com.csd_tarrific.notification_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.regions.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class SqsConfig {

    private static final Logger logger = LoggerFactory.getLogger(SqsConfig.class);

    @Value("${aws.sqs.region}")
    private String region;

    @Value("${aws.sqs.access-key-id}")
    private String accessKeyId;

    @Value("${aws.sqs.secret-access-key}")
    private String secretAccessKey;

    @Bean
    public SqsClient sqsClient() {
        try {
            return SqsClient.builder()
                    .region(Region.of(region))
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKeyId, secretAccessKey)))
                    .build();

        } catch (Exception e) {
            logger.error("Failed to initialize SQS client: {}", e.getMessage());
            throw new RuntimeException("Failed to initialize SQS client", e);
        }
    }
}
