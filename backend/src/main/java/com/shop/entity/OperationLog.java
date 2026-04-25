package com.shop.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "operation_logs")
public class OperationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    private String username;
    
    private String realName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OperationType operationType;
    
    private String module;
    
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String requestParams;
    
    @Column(columnDefinition = "TEXT")
    private String responseResult;
    
    private String requestMethod;
    
    private String requestUrl;
    
    private String clientIp;
    
    private String userAgent;
    
    private Long executionTime;
    
    private Boolean success;
    
    private String errorMessage;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (success == null) {
            success = true;
        }
        createdAt = LocalDateTime.now();
    }
}
