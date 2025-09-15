package com.fitness.aiservice.service;

import com.fitness.aiservice.apiResponse.ApiResponse;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommendationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RecommendationsService {
    private final RecommendationRepository recommendationRepository;
    private static final Logger logger = LoggerFactory.getLogger(RecommendationsService.class);

    public RecommendationsService(RecommendationRepository recommendationRepository) {
        this.recommendationRepository = recommendationRepository;
    }

    public ResponseEntity<ApiResponse<List<Recommendation>>> getUserRecommendation(String userId) {
        try {
            return ApiResponse.success(HttpStatus.OK, recommendationRepository.findByUserId(userId));
        } catch (Exception e) {
            logger.error("Unable to get recommendations for user: {}", e.getMessage());
            return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to get recommendations for user: " + e.getMessage());
        }
    }

    public ResponseEntity<ApiResponse<Recommendation>> getActivityRecommendation(String activityId) {
        try {
            Optional<Recommendation> recommendation = recommendationRepository.findByActivityId(activityId);

            if (recommendation.isEmpty()) {
                return ApiResponse.error(HttpStatus.OK, "No recommendation found for this activity: " + activityId);
            }

            return ApiResponse.success(HttpStatus.OK, recommendation.get());
        } catch (Exception e) {
            logger.error("Unable to get activity recommendations: {}", e.getMessage());
            return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to get activity recommendations: " + e.getMessage());
        }
    }
}
