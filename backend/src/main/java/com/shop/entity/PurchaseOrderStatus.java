package com.shop.entity;

public enum PurchaseOrderStatus {
    DRAFT("草稿"),
    PENDING_APPROVAL("待审批"),
    APPROVED("已审批"),
    REJECTED("已拒绝"),
    PARTIALLY_RECEIVED("部分入库"),
    FULLY_RECEIVED("全部入库"),
    CANCELLED("已取消");
    
    private final String description;
    
    PurchaseOrderStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
