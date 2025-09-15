package com.fitness.aiservice.controller;

import com.fitness.aiservice.apiResponse.ApiResponse;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.service.RecommendationsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/recommendations")
public class RecommendationsController {
    private final RecommendationsService recommendationsService;

    public RecommendationsController(RecommendationsService recommendationsService) {
        this.recommendationsService = recommendationsService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Recommendation>>> getUserRecommendation(@PathVariable String userId) {
        return recommendationsService.getUserRecommendation(userId);
    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<ApiResponse<Recommendation>> getActivityRecommendation(@PathVariable String activityId) {
        // Get recommendation for one activity
        return recommendationsService.getActivityRecommendation(activityId);
    }
}
