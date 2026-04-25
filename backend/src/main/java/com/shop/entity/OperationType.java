package com.shop.entity;

public enum OperationType {
    LOGIN("登录"),
    LOGOUT("登出"),
    CREATE("新增"),
    UPDATE("修改"),
    DELETE("删除"),
    QUERY("查询"),
    IMPORT("导入"),
    EXPORT("导出"),
    UPLOAD("上传"),
    DOWNLOAD("下载"),
    APPROVE("审批"),
    REJECT("拒绝"),
    CANCEL("取消"),
    RECEIVE("入库"),
    CHECKOUT("收银"),
    OTHER("其他");
    
    private final String description;
    
    OperationType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
