package com.fitness.activityservice.service;

import com.fitness.activityservice.apiResponse.ApiResponse;
import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.model.Activity;
import com.fitness.activityservice.repository.ActivityRepository;
import com.fitness.activityservice.response.ActivityResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final UserValidationService userValidationService;
    @Value("${rabbitmq.exchange.name}")
    private String exchange;
    @Value("${rabbitmq.routing.key}")
    private String routingKey;
    private final RabbitTemplate rabbitTemplate;
    private static final Logger logger = LoggerFactory.getLogger(ActivityService.class);

    public ActivityService(ActivityRepository activityRepository, UserValidationService userValidationService
                            ,RabbitTemplate rabbitTemplate) {
        this.activityRepository = activityRepository;
        this.userValidationService = userValidationService;
        this.rabbitTemplate = rabbitTemplate;
    }

    public ResponseEntity<ApiResponse<ActivityResponse>> trackActivity(ActivityRequest request) {
        try {
            boolean isValidUser = userValidationService.validateUserId(request.getUserId());
            if (!isValidUser) {
                return ApiResponse.error(HttpStatus.NOT_FOUND, "Invalid user: " + request.getUserId());
            }

            Activity activity = Activity.builder()
                    .userId(request.getUserId())
                    .type(request.getType())
                    .duration(request.getDuration())
                    .caloriesBurned(request.getCaloriesBurned())
                    .startTime(request.getStartTime())
                    .additionalMetrics(request.getAdditionalMetrics())
                    .build();
            Activity savedActivity = activityRepository.save(activity);

            // Publish to rabbit mq for AI processing
            try {
                rabbitTemplate.convertAndSend(exchange, routingKey, savedActivity);
            } catch (Exception e) {
                logger.error("Failed to publish activity to RabbitMQ!: {}", e);
            }

            return ApiResponse.success(HttpStatus.OK, mapToResponse(savedActivity));
        } catch (Exception e) {
            logger.error("Unable to track activity: {}", e.getMessage());
            return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to track activity: " + e.getMessage());
        }
    }

    private ActivityResponse mapToResponse(Activity activity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId());
        response.setUserId(activity.getUserId());
        response.setType(activity.getType());
        response.setDuration(activity.getDuration());
        response.setCaloriesBurned(activity.getCaloriesBurned());
        response.setStartTime(activity.getStartTime());
        response.setAdditionalMetrics(activity.getAdditionalMetrics());
        response.setCreatedAt(activity.getCreatedAt());
        response.setUpdatedAt(activity.getUpdatedAt());

        return response;
    }

    public ResponseEntity<ApiResponse<List<ActivityResponse>>> getUserActivities(String userId) {
        try {
            List<Activity> activities = activityRepository.findByUserId(userId);

            return ApiResponse.success(HttpStatus.OK,
                                        activities
                                                .stream()
                                                .map(this::mapToResponse)
                                                .collect(Collectors.toList()));
        } catch (Exception e) {
            logger.error("Unable to get activities for user!: {}", e.getMessage());
            return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to get activities for user: " + e.getMessage());
        }
    }

    public ResponseEntity<ApiResponse<ActivityResponse>> getUserActivity(String activityId) {
        try {
            if (!activityRepository.existsById(activityId)) {
                return ApiResponse.error(HttpStatus.NOT_FOUND, "Activity not found with ID: " + activityId);
            }
            Activity activity = activityRepository.findById(activityId).get();

            return ApiResponse.success(HttpStatus.OK, mapToResponse(activity));
        } catch (Exception e) {
            logger.error("Unable to get activity: {}", e.getMessage());
            return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to get activity: " + e.getMessage());
        }
    }
}
