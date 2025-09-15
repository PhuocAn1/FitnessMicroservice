package com.fitness.userservice.config;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeyCloakConfig {
    @Bean
    public Keycloak keycloak() {
        return KeycloakBuilder.builder()
                .serverUrl("http://localhost:8181") // Keycloak server URL
                .realm("master") // Realm with admin access
                .clientId("admin-cli") // Client ID for admin access
                .username("admin") // Admin username
                .password("admin") // Admin password
                .build();
    }
}
