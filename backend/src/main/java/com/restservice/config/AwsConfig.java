package com.restservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.regions.Region;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class AwsConfig {

    @Bean
    public CognitoIdentityProviderClient cognito(@Value("${VITE_COGNITO_REGION}") String region) {
        return CognitoIdentityProviderClient.builder()
            .region(Region.of(region))
            .build();
    }
}
