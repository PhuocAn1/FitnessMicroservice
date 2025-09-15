package com.fitness.userservice.service;

import com.fitness.userservice.apiResponse.ApiResponse;
import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.model.User;
import com.fitness.userservice.repository.UserRepository;
import com.fitness.userservice.response.UserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final KeyCloakUserService keyCloakUserService;
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    public UserService(KeyCloakUserService keyCloakUserService, UserRepository userRepository) {
        this.userRepository = userRepository;
        this.keyCloakUserService = keyCloakUserService;
    }

    public ResponseEntity<ApiResponse<UserResponse>> getUserProfile(String userId) {
        try {
            if (!userRepository.existsById(userId)) {
                return ApiResponse.error(HttpStatus.NOT_FOUND, "Unable to find user with id: " + userId);
            }
            User user = userRepository.findById(userId).get();

            UserResponse userResponse = new UserResponse(user.getId(),
                                                        user.getKeyCloakId(),
                                                        user.getEmail(),
                                                        user.getUsername(),
                                                        user.getPassword(),
                                                        user.getFirstName(),
                                                        user.getLastName(),
                                                        user.getCreatedAt(),
                                                        user.getUpdatedAt());

            return ApiResponse.success(HttpStatus.OK, userResponse);
        } catch (Exception e) {
            logger.error("Unable to find userID: {}", e.getMessage());
            return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to find userID: " + e.getMessage());
        }
    }

    public ResponseEntity<ApiResponse<UserResponse>> register(RegisterRequest registerRequest) {
        try {

            if (userRepository.existsByEmail(registerRequest.getEmail())) {
                // If the user already exist, return the user
                /*
                User existingUser = userRepository.findByEmail(registerRequest.getEmail());
                existingUser.setEmail(registerRequest.getEmail());
                existingUser.setPassword(registerRequest.getPassword());
                existingUser.setFirstName(registerRequest.getFirstName());
                existingUser.setLastName(registerRequest.getLastName());

                User saveUser = userRepository.save(existingUser);
                UserResponse userResponse = new UserResponse(
                        saveUser.getId(),
                        saveUser.getKeyCloakId(),
                        saveUser.getEmail(),
                        saveUser.getPassword(),
                        saveUser.getFirstName(),
                        saveUser.getLastName(),
                        saveUser.getCreatedAt(),
                        saveUser.getUpdatedAt()
                );
                */
                return ApiResponse.error(HttpStatus.BAD_REQUEST, "Email already exist!");
                //return ApiResponse.success(HttpStatus.OK, userResponse);
            }

            if (userRepository.existsByUsername(registerRequest.getUsername())) {
                return ApiResponse.error(HttpStatus.BAD_REQUEST, "Username: " + registerRequest.getUsername() + " has already exist.");
            }

            // Create a user in keycloak first
            String keyCloakId;
            try {
                keyCloakId = keyCloakUserService.createUserInKeycloak(
                        registerRequest.getUsername(),
                        registerRequest.getEmail(),
                        registerRequest.getPassword(),
                        registerRequest.getFirstName(),
                        registerRequest.getLastName()
                );

                if (keyCloakId == null) {
                    logger.warn("Keycloak id being returned is NULL.");
                }
            } catch (RuntimeException e) {
                logger.error("Unable to create user: {}", e.getMessage());
                return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
            } catch (Exception e) {
                logger.error("Unable to create user: {}", e.getMessage());
                return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
            }

            // Create a user to store in my database
            User user = new User();
            user.setEmail(registerRequest.getEmail());
            user.setKeyCloakId(keyCloakId);
            user.setPassword(registerRequest.getPassword());
            user.setUsername(registerRequest.getUsername());
            user.setFirstName(registerRequest.getFirstName());
            user.setLastName(registerRequest.getLastName());

            User saveUser = userRepository.save(user);
            UserResponse userResponse = new UserResponse(
                    saveUser.getId(),
                    saveUser.getKeyCloakId(),
                    saveUser.getEmail(),
                    saveUser.getUsername(),
                    saveUser.getPassword(),
                    saveUser.getFirstName(),
                    saveUser.getLastName(),
                    saveUser.getCreatedAt(),
                    saveUser.getUpdatedAt()
            );

            return ApiResponse.success(HttpStatus.OK, userResponse);
        } catch (Exception e) {
            logger.error("Unable to create user: {}", e.getMessage());
            return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    public ResponseEntity<Boolean> existsByUserId(String userId) {
        try {
            boolean isValid = false;
            isValid = userRepository.existsById(userId);
            logger.info("isValid: {}", isValid);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            logger.error("Unable to validate user Id: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(false);
        }
        //return ResponseEntity.ok(userRepository.existsById(userId));
    }

    public ResponseEntity<Boolean> existsByKeyCloakId(String keyCloakId) {
        try {
            boolean isValid = false;
            isValid = userRepository.existsByKeyCloakId(keyCloakId);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            logger.error("Unable to validate user Id: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(false);
        }
    }
}
    