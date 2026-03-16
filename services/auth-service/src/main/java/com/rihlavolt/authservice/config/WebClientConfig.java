package com.rihlavolt.authservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * WebClientConfig
 *
 * Spring configuration class that creates a shared {@link WebClient} bean
 * pre-configured with the Keycloak base URL.
 *
 * <p>The base URL is read from {@code keycloak.server-url} in the config-repo
 * (e.g. {@code http://keycloak:8080}). All Keycloak HTTP calls in the service
 * use this bean so the base URL is defined in exactly one place.</p>
 */
@Configuration
public class WebClientConfig {

    /** Keycloak base URL injected from config-server (e.g. http://keycloak:8080) */
    @Value("${keycloak.server-url}")
    private String keycloakServerUrl;

    /**
     * Creates a {@link WebClient} instance with {@code keycloakServerUrl} as base URL.
     *
     * @return configured WebClient bean
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .baseUrl(keycloakServerUrl)
                .build();
    }
}
