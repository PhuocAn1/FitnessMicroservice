package com.fitness.activityservice.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    // A configuration class to define web client builder

    @Bean
    @LoadBalanced // This allows the web client to resolve the service name via eureka
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient userServiceWebClient(WebClient.Builder webClientBuilder) {
        // This is configured to point to the user service
        return webClientBuilder
                .baseUrl("http://USER-SERVICE")
                .build();
    }
}
