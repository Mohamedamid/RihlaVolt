package com.rihlavolt.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * SecurityConfig (Reactive / WebFlux)
 *
 * Spring Cloud Gateway runs on WebFlux (Netty reactive stack), so we use
 * ServerHttpSecurity instead of servlet-based HttpSecurity.
 *
 * Public routes (no JWT required):
 *   - /api/auth/**   → login & register (auth-service)
 *   - /actuator/**   → health checks
 *
 * Everything else requires a valid Bearer JWT issued by Keycloak.
 * The JWKS URI is configured in gateway.properties.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(exchanges -> exchanges
                // Public: auth endpoints (login / register) — no token needed
                .pathMatchers("/api/auth/**").permitAll()
                // Public: actuator health checks
                .pathMatchers("/actuator/**").permitAll()
                // Everything else requires a valid Keycloak JWT
                .anyExchange().authenticated()
            )
            // Validate JWT using JWKS URI from gateway.properties
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> {})
            );

        return http.build();
    }
}
