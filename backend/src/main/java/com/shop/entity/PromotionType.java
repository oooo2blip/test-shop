package com.shop.entity;

public enum PromotionType {
    FULL_REDUCTION("满减"),
    TIME_LIMITED_SPECIAL("限时特价"),
    COUPON("优惠券");
    
    private final String description;
    
    PromotionType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
