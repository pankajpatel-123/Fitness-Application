package com.fitness.aiservice.model;


import com.fitness.aiservice.util.ListToJsonConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "recommendations")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String activityId;
    private String userId;
    private String activityType;

    @Lob
    @Column(columnDefinition = "MEDIUMTEXT")
    private String recommendation;

    @Lob
    @Column(columnDefinition = "MEDIUMTEXT")
    @Convert(converter = ListToJsonConverter.class)
    private List<String> improvements;

    @Lob
    @Column(columnDefinition = "MEDIUMTEXT")
    @Convert(converter = ListToJsonConverter.class)
    private List<String> suggestions;

    @Lob
    @Column(columnDefinition = "MEDIUMTEXT")
    @Convert(converter = ListToJsonConverter.class)
    private  List<String> safety;

    private LocalDateTime createdAt;
}
