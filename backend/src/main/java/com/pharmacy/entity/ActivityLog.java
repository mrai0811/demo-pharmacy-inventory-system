package com.pharmacy.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class ActivityLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String action;
    private String entityType;
    private String entityName;
    private String details;
    private LocalDateTime createdAt;

    public ActivityLog(String action, String entityType, String entityName, String details) {
        this.action = action;
        this.entityType = entityType;
        this.entityName = entityName;
        this.details = details;
        this.createdAt = LocalDateTime.now();
    }
}
