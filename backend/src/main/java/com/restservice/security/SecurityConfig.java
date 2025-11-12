package com.restservice.security;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

@Configuration
@Profile("!test")
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private static final String ACCESS_TOKEN_COOKIE = "ACCESS_TOKEN";

    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable()).cors(cors -> cors.configurationSource(request -> {
            var cfg = new CorsConfiguration();
            // TODO: set your frontend origin(s)
            cfg.setAllowedOrigins(
                    List.of("http://localhost:5173", "http://localhost:3000", "https://tariff.kainoaho.com",
                            "https://trade-term-hub.kainoaho.com", "http://trade-term-hub.kainoaho.com"));
            cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
            cfg.setAllowedHeaders(List.of("*"));
            cfg.setAllowCredentials(true); // needed if you send cookies cross-site
            return cfg;
        })).sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/auth/**", "/public/**").permitAll()
                        .requestMatchers(antMatcher("/**/public/**")).permitAll()
                        .requestMatchers("/tariffs/public", "/tariffs/public/**", "/hscodes/public",
                                "/hscodes/public/**")
                        .permitAll().requestMatchers(HttpMethod.GET, "/setting/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/tariffs/**", "/destinationCharges/**", "/setting/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/tariffs/**", "/destinationCharges/**", "/setting/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/tariffs/**", "/destinationCharges/**", "/setting/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/tariffs/**", "/destinationCharges/**", "/setting/**")
                        .hasRole("ADMIN").requestMatchers("/swagger-ui/**", "/v3/api-docs/**").hasRole("ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN").anyRequest().authenticated())
                .oauth2ResourceServer(rs -> rs
                        // 1) Validate Cognito JWTs
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(cognitoJwtAuthConverter()))
                        // 2) Also accept tokens from the ACCESS_TOKEN cookie
                        .bearerTokenResolver(cookieOrHeaderBearerTokenResolver()));

        return http.build();
    }

    /**
     * Reads bearer token from Authorization header OR ACCESS_TOKEN cookie.
     */
    @Bean
    BearerTokenResolver cookieOrHeaderBearerTokenResolver() {
        return request -> {
            // Try header first (standard)
            DefaultBearerTokenResolver header = new DefaultBearerTokenResolver();
            String token = header.resolve(request);
            if (token != null)
                return token;

            // Fallback to cookie
            if (request.getCookies() != null) {
                for (var c : request.getCookies()) {
                    if (ACCESS_TOKEN_COOKIE.equals(c.getName()) && c.getValue() != null && !c.getValue().isBlank()) {
                        return c.getValue();
                    }
                }
            }
            return null;
        };
    }

    /**
     * Maps: - "cognito:groups": ["admin","manager"] -> ROLE_ADMIN, ROLE_MANAGER -
     * plus any "scope" claims (if present) -> SCOPE_*
     */
    @Bean
    JwtAuthenticationConverter cognitoJwtAuthConverter() {
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(jwt -> {
            @SuppressWarnings("unchecked")
            List<String> groups = (List<String>) jwt.getClaims().getOrDefault("cognito:groups", List.of());
            List<GrantedAuthority> roles = groups.stream()
                    .map(g -> new SimpleGrantedAuthority("ROLE_" + g.toUpperCase())).collect(Collectors.toList());
            return roles.stream().collect(Collectors.toSet()); // include only roles if you prefer
        });
        return conv;
    }
}
