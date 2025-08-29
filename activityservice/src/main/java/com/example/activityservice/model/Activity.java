package com.example.activityservice.model;

import com.example.activityservice.config.MapToJsonConverter;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.core.StandardReflectionParameterNameDiscoverer;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.lang.annotation.Documented;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "activities")
@EntityListeners(AuditingEntityListener.class)  // <== REQUIRED!

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String userId;
    private ActivityType type;
    private  Integer duration;
    private Integer caloriesBurned;
    private LocalDateTime startTime;

    @Convert(converter = MapToJsonConverter.class)

    private Map<String, Object> additionalMetrics;


    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;

}
