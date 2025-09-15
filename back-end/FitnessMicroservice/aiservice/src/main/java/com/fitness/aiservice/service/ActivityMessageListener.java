package com.fitness.aiservice.service;

import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommendationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ActivityMessageListener {
    private final ActivityAIService aiService;
    private final RecommendationRepository recommendationRepository;

    public ActivityMessageListener(ActivityAIService aiService, RecommendationRepository recommendationRepository) {
        this.aiService = aiService;
        this.recommendationRepository = recommendationRepository;
    }

    @RabbitListener(queues = "activity.queue")
    public void processActivity(Activity activity) {
        log.info("Receive activity for processing: {}", activity.getId());
        //log.info("Generated recommendation: {}", aiService.generateRecommendation(activity));

        Recommendation recommendation = aiService.generateRecommendation(activity);

        if (recommendation != null) {
            //log.info("Saving recommendation to database: {}", recommendation.getActivityType());
            recommendationRepository.save(recommendation);
        }
    }
}
