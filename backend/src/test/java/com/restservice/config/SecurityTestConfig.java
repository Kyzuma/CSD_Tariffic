package com.restservice.config;

import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.security.oauth2.jwt.JwtDecoder;

/** Test-only configuration to satisfy security beans during tests. */
@TestConfiguration
public class SecurityTestConfig {

    @Bean
    @Primary
    public JwtDecoder jwtDecoder() {
        // return a Mockito mock so controllers depending on JwtDecoder can start
        return Mockito.mock(JwtDecoder.class);
    }

    @Bean
    @Primary
    public software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient cognitoClient() {
        return Mockito
                .mock(software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient.class);
    }
}
