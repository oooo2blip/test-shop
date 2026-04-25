package com.shop.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "receipt_templates")
public class ReceiptTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String type;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    private String header;
    
    private String footer;
    
    private String shopName;
    
    private String shopAddress;
    
    private String shopPhone;
    
    private String logo;
    
    private Boolean showLogo;
    
    private Boolean showDateTime;
    
    private Boolean showOrderNo;
    
    private Boolean showCashier;
    
    private Boolean showMember;
    
    private Boolean showDiscount;
    
    private Boolean showPoints;
    
    @Column(nullable = false)
    private Boolean isDefault;
    
    @Column(nullable = false)
    private Boolean enabled;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        if (isDefault == null) {
            isDefault = false;
        }
        if (enabled == null) {
            enabled = true;
        }
        if (showLogo == null) {
            showLogo = false;
        }
        if (showDateTime == null) {
            showDateTime = true;
        }
        if (showOrderNo == null) {
            showOrderNo = true;
        }
        if (showCashier == null) {
            showCashier = true;
        }
        if (showMember == null) {
            showMember = true;
        }
        if (showDiscount == null) {
            showDiscount = true;
        }
        if (showPoints == null) {
            showPoints = true;
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
