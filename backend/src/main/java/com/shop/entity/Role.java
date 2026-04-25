package com.shop.entity;

public enum Role {
    ADMIN("管理员"),
    MANAGER("店长"),
    CLERK("店员");
    
    private final String description;
    
    Role(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
