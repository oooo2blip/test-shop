package com.shop.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    private Long relatedId;
    
    private String relatedType;
    
    private String link;
    
    private Integer priority;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime readAt;
    
    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = NotificationStatus.UNREAD;
        }
        if (priority == null) {
            priority = 0;
        }
        createdAt = LocalDateTime.now();
    }
}
