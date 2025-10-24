package com.restservice.config;

import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;

/**
 * Test-only AWS config: provide a Mockito mock for Cognito client to avoid real
 * AWS calls.
 */
@TestConfiguration
public class AwsTestConfig {

    @Bean
    @Primary
    public CognitoIdentityProviderClient cognitoClient() {
        return Mockito.mock(CognitoIdentityProviderClient.class);
    }
}
