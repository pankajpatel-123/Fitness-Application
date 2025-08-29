package com.example.activityservice.dto;

import com.example.activityservice.model.ActivityType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActivityResponse {

    @Id
    private String id;
    private String userId;
    private ActivityType type;
    private  Integer duration;
    private Integer caloriesBurned;
    private LocalDateTime startTime;
private Map<String, Object> additionalMetrics;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
