package com.restservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import software.amazon.awssdk.auth.credentials.*;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;

@Configuration
public class AwsConfig {

    /**
     * 1️⃣ Provide credentials: - If AWS_KEY_ID / AWS_SECRET are set in .env or
     * environment → use them. - Otherwise, use the default AWS credentials chain
     * (env vars, AWS_PROFILE, IAM role, etc.).
     */
    @Bean
    public AwsCredentialsProvider awsCredentialsProvider(@Value("${AWS_ACCESS_KEY_ID:}") String accessKey,
            @Value("${AWS_SECRET_ACCESS_KEY:}") String secretKey) {
        if (!accessKey.isBlank() && !secretKey.isBlank()) {
            // Use static credentials for local dev/testing
            return StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey));
        }
        // Use default provider chain (CLI profile, IAM role, etc.)
        return DefaultCredentialsProvider.create();
    }

    /**
     * 2️⃣ Configure AWS Region (required)
     */
    @Bean
    public Region awsRegion(@Value("${VITE_COGNITO_REGION}") String region) {
        return Region.of(region);
    }

    /**
     * 3️⃣ Provide a CognitoIdentityProviderClient bean
     */
    @Bean
    public CognitoIdentityProviderClient cognito(AwsCredentialsProvider credentialsProvider, Region region) {
        return CognitoIdentityProviderClient.builder().region(region).credentialsProvider(credentialsProvider).build();
    }
}
