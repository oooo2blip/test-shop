package com.shop.entity;

public enum CouponStatus {
    AVAILABLE("可用"),
    USED("已使用"),
    EXPIRED("已过期"),
    CANCELLED("已取消");
    
    private final String description;
    
    CouponStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
