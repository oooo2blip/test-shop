package com.shop.entity;

public enum PromotionStatus {
    DRAFT("草稿"),
    ACTIVE("进行中"),
    EXPIRED("已过期"),
    CANCELLED("已取消");
    
    private final String description;
    
    PromotionStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
