package com.fitness.activityservice.controller;

import com.fitness.activityservice.apiResponse.ApiResponse;
import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.response.ActivityResponse;
import com.fitness.activityservice.service.ActivityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("activities")
public class ActivityController {
    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ActivityResponse>>> getUserActivities(@RequestHeader("X-User-ID") String userId) {
        return activityService.getUserActivities(userId);
    }

    @GetMapping("/{activityId}")
    public ResponseEntity<ApiResponse<ActivityResponse>> getUserActivity(@PathVariable String activityId) {
        return activityService.getUserActivity(activityId);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ActivityResponse>> trackActivity(@RequestBody ActivityRequest request
        , @RequestHeader("X-User-ID") String userId) {
        // We are passing the keycloak ID and not the user ID from our own db
        if (userId != null) {
            request.setUserId(userId);
        }
        return activityService.trackActivity(request);
    }
}
