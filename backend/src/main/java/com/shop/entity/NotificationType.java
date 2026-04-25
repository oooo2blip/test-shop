package com.shop.entity;

public enum NotificationType {
    LOW_STOCK("库存预警"),
    NEW_ORDER("新订单提醒"),
    ORDER_COMPLETED("订单完成提醒"),
    MEMBER_BIRTHDAY("会员生日提醒"),
    PROMOTION_START("促销活动开始提醒"),
    SYSTEM("系统通知"),
    OTHER("其他通知");
    
    private final String description;
    
    NotificationType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
