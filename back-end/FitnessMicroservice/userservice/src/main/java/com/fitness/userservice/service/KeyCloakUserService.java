package com.fitness.userservice.service;

import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class KeyCloakUserService {
    private final Keycloak keycloak;
    private static final Logger logger = LoggerFactory.getLogger(KeyCloakUserService.class);

    public KeyCloakUserService(Keycloak keycloak) {
        this.keycloak = keycloak;
    }

    public String createUserInKeycloak(String username, String email, String password, String firstName, String lastName) {
        // Prepare user representation
        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(true);

        // Set password
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);
        user.setCredentials(Collections.singletonList(credential));

        // Access the realm
        RealmResource realmResource = keycloak.realm("fitness-oauth2"); // Replace with your realm name
        Response response = realmResource.users().create(user);

        // Check if user creation was successful
        if (response.getStatus() == 201) {
            // Extract user ID from the response location header
            String locationHeader = response.getLocation().toString();
            String userId = locationHeader.substring(locationHeader.lastIndexOf("/") + 1);
            return userId;
        } else {
            throw new RuntimeException("Failed to create user in Keycloak: " + response.getStatusInfo().getReasonPhrase());
        }
    }
}

