package com.restservice.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import com.restservice.service.ScheduledNotificationService;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@TestConfiguration
public class SecurityTestConfig {

    public static final String MOCK_ADMIN_TOKEN = "mock-admin-token";
    public static final String MOCK_USER_TOKEN = "mock-user-token";

    @Bean
    @Primary
    public JwtDecoder jwtDecoder() {
        JwtDecoder decoder = mock(JwtDecoder.class);

        // Mock JWT for admin user
        Map<String, Object> adminClaims = new HashMap<>();
        adminClaims.put("cognito:groups", List.of("admin"));
        adminClaims.put("sub", "test-admin-user");
        Jwt adminJwt = new Jwt(MOCK_ADMIN_TOKEN, Instant.now(), Instant.now().plusSeconds(3600), Map.of("alg", "none"),
                adminClaims);

        // Mock JWT for regular user
        Map<String, Object> userClaims = new HashMap<>();
        userClaims.put("cognito:groups", List.of("user"));
        userClaims.put("sub", "test-regular-user");
        Jwt userJwt = new Jwt(MOCK_USER_TOKEN, Instant.now(), Instant.now().plusSeconds(3600), Map.of("alg", "none"),
                userClaims);

        // Configure the mock to return appropriate JWT based on token string
        when(decoder.decode(MOCK_ADMIN_TOKEN)).thenReturn(adminJwt);
        when(decoder.decode(MOCK_USER_TOKEN)).thenReturn(userJwt);
        when(decoder.decode(anyString())).thenReturn(userJwt); // default to user

        return decoder;
    }

    @Bean
    public ScheduledNotificationService scheduledNotificationService() {
        return mock(ScheduledNotificationService.class);
    }

    @Bean
    @Primary
    public JwtAuthenticationConverter cognitoJwtAuthConverter() {
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(jwt -> {
            @SuppressWarnings("unchecked")
            List<String> groups = (List<String>) jwt.getClaims().getOrDefault("cognito:groups", List.of());
            return groups.stream().map(g -> new SimpleGrantedAuthority("ROLE_" + g.toUpperCase()))
                    .collect(Collectors.toSet());
        });
        return conv;
    }
}
