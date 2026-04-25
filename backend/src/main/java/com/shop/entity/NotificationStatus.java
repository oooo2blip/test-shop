package com.shop.entity;

public enum NotificationStatus {
    UNREAD("未读"),
    READ("已读"),
    ARCHIVED("已归档");
    
    private final String description;
    
    NotificationStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
