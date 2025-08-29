package com.example.activityservice.service;

import com.example.activityservice.dto.ActivityRequest;
import com.example.activityservice.dto.ActivityResponse;
import com.example.activityservice.exception.ActivityNotFoundException;
import com.example.activityservice.exception.UserNotFoundException;
import com.example.activityservice.model.Activity;
import com.example.activityservice.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final RabbitTemplate rabbitTemplate;
    private final WebClient userServiceWebClient;

    @Value("${rabbitmq.exchange.name}")
    private String exchange;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    // ✅ Now accepting token as a method argument
    public ActivityResponse trackActivity(ActivityRequest request, String token) {
        boolean isValidUser = validateUserFromUserService(request.getUserId(), token);
        if (!isValidUser) {
            throw new UserNotFoundException("Invalid User: " + request.getUserId());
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

        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, savedActivity);
        } catch (Exception e) {
            log.error("Failed to publish activity for user {} to RabbitMQ", request.getUserId(), e);
        }

        return mapToResponse(savedActivity);
    }

    public ActivityResponse getActivityById(String activityId) {
        return activityRepository.findById(activityId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ActivityNotFoundException("Activity not found with id: " + activityId));
    }

    public List<ActivityResponse> getUserActivities(UUID userId, String token) {
        boolean isValidUser = validateUserFromUserService(userId.toString(), token);
        if (!isValidUser) {
            throw new UserNotFoundException("User not authorized: " + userId);
        }

        List<Activity> activities = activityRepository.findByUserId(userId.toString());
        return activities.stream().map(this::mapToResponse).toList();
    }

    private boolean validateUserFromUserService(String userId, String token) {
        Boolean isValid = userServiceWebClient.get()
                .uri("/api/users/{userId}/validate", userId)
                .header("Authorization", token)
                .retrieve()
                .bodyToMono(Boolean.class)
                .onErrorReturn(false)
                .block();

        return Boolean.TRUE.equals(isValid);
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
}
