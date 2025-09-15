package com.fitness.activityservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class UserValidationService {
    // This is the service that will be interacted with the user service
    private final WebClient userServiceWebClient;
    private static final Logger logger = LoggerFactory.getLogger(UserValidationService.class);

    public UserValidationService(WebClient userServiceWebClient) {
        this.userServiceWebClient = userServiceWebClient;
    }

    public boolean validateUserId(String userId) {
        try {
            // This make the api call
            return Boolean.TRUE.equals(userServiceWebClient
                    .get()
                    .uri("/api/users/{userId}/validate", userId)
                    .retrieve() // This make the api call
                    .bodyToMono(Boolean.class)
                    .block());
        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                logger.error("Unable to find user with id: {}", userId);
            }
            else if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                logger.error("Invalid request: {}", e.getMessage());
            }
            return false;
        } catch (WebClientRequestException e) {
            logger.error("Failed to contact user service for userId: {}. Error: {}", userId, e.getMessage());
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error while validating userId: {}. Error: {}", userId, e.getMessage());
            return false;
        }
    }
}
