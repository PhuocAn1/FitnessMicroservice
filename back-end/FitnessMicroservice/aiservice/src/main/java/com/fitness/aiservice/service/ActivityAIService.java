package com.fitness.aiservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class ActivityAIService {
    private final GeminiService geminiService;
    private static final Logger logger = LoggerFactory.getLogger(ActivityAIService.class);

    public ActivityAIService(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public Recommendation generateRecommendation(Activity activity) {
        String prompt = createPromptForActivity(activity);
        String aiResponse = geminiService.getAnswer(prompt);

        //logger.info("Response from gemini: {}", aiResponse);

        return processAiResponse(activity, aiResponse);
    }

    private String createPromptForActivity(Activity activity) {
        return String.format("""
        Analyze this fitness activity and provide detailed recommendations in the following EXACT JSON format:
        {
          "analysis": {
            "overall": "Overall analysis here",
            "pace": "Pace analysis here",
            "heartRate": "Heart rate analysis here",
            "caloriesBurned": "Calories analysis here"
          },
          "improvements": [
            {
              "area": "Area name",
              "recommendation": "Detailed recommendation"
            }
          ],
          "suggestions": [
            {
              "workout": "Workout name",
              "description": "Detailed workout description"
            }
          ],
          "safety": [
            "Safety point 1",
            "Safety point 2"
          ]
        }

        Analyze this activity:
        Activity Type: %s
        Duration: %d minutes
        Calories Burned: %d
        Additional Metrics: %s
        
        Provide detailed analysis focusing on performance, improvements, next workout suggestions, and safety guidelines.
        Ensure the response follows the EXACT JSON format shown above.
        """,
                activity.getType(),
                activity.getDuration(),
                activity.getCaloriesBurned(),
                activity.getAdditionalMetrics()
        );
    }

    private Recommendation processAiResponse(Activity activity, String aiResponse) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(aiResponse);

            JsonNode textNode = rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text");

            String jsonContent = textNode.asText()
                    .replaceAll("```json\\n", "")
                    .replaceAll("\\n```", "")
                    .trim();

            logger.info("Parsed respond from AI: {}", jsonContent);

            // Extract analysis and combine it into a single string
            JsonNode analysisJson = mapper.readTree(jsonContent);
            JsonNode analysisNode = analysisJson.path("analysis");
            StringBuilder fullAnalysis = new StringBuilder();
            addAnalysisSection(fullAnalysis, analysisNode, "overall", "Overall:");
            addAnalysisSection(fullAnalysis, analysisNode, "pace", "Pace:");
            addAnalysisSection(fullAnalysis, analysisNode, "heartRate", "Heart rate:");
            addAnalysisSection(fullAnalysis, analysisNode, "caloriesBurned", "Calories:");

            // Process improvements from the response
            List<String> improvements = extractImprovement(analysisJson.path("improvements"));

            // Process suggestions from the response
            List<String> suggestions = extractSuggestion(analysisJson.path("suggestions"));

            // Process safety from the response
            List<String> safety = extractSafetyGuidelines(analysisJson.path("safety"));

            return Recommendation.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .activityType(activity.getType())
                    .recommendation(fullAnalysis.toString().trim())
                    .suggestions(suggestions)
                    .improvements(improvements)
                    .safety(safety)
                    .createdAt(LocalDateTime.now())
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return generateDefaultRecommendation(activity);
        }
    }

    private Recommendation generateDefaultRecommendation(Activity activity) {
        return Recommendation.builder()
                .id(activity.getId())
                .userId(activity.getUserId())
                .activityType(activity.getType())
                .recommendation("Unable to generate detailed analysis.")
                .improvements(Collections.singletonList("Continue with your current routine."))
                .suggestions(Collections.singletonList("Consider consulting a fitness professional."))
                .safety(Arrays.asList(
                        "Always warm up before excercise",
                        "Stay hydrated",
                        "Listen to your body"
                ))
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<String> extractSafetyGuidelines(JsonNode safetyNode) {
        // This function process the JSON safety part of the response to match the Recommendation class
        List<String> safetyList = new ArrayList<>();

        if(safetyNode.isArray()) {
            safetyNode.forEach(item -> {
                safetyList.add(item.asText());
            });
        }

        return safetyList.isEmpty() ?
                Collections.singletonList("Follow general safety guidelines") :
                safetyList;
    }

    private List<String> extractSuggestion(JsonNode suggestionsNode) {
        // This function process the JSON suggestions part of the response to match the Recommendation class
        List<String> suggestionsList = new ArrayList<>();

        if(suggestionsNode.isArray()) {
            suggestionsNode.forEach(suggestion -> {
                String workOut = suggestion.path("workout").asText();
                String description = suggestion.path("description").asText();

                suggestionsList.add(String.format("%s: %s", workOut, description));
            });
        }

        return suggestionsList.isEmpty() ?
                Collections.singletonList("No specific suggestion provided") :
                suggestionsList;
    }

    private List<String> extractImprovement(JsonNode improvementsNode) {
        // This function process the JSON improvement part of the response to match the Recommendation class
        List<String> improvementsList = new ArrayList<>();

        if(improvementsNode.isArray()) {
            improvementsNode.forEach(improvement -> {
                String area = improvement.path("area").asText();
                String detail = improvement.path("recommendation").asText();

                improvementsList.add(String.format("%s: %s", area, detail));
            });
        }

        return improvementsList.isEmpty() ?
                Collections.singletonList("No specific improvement provided") :
                improvementsList;
    }

    private void addAnalysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String key, String prefix) {
        // This function help combine the analysis part in the response into a single line.
        if (!analysisNode.path(key).isMissingNode()) {
            fullAnalysis.append(prefix)
                    .append(analysisNode.path(key).asText())
                    .append("\n\n");
        }
    }
}
