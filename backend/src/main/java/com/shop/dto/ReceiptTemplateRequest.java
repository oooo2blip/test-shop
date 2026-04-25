package com.shop.dto;

import lombok.Data;

@Data
public class ReceiptTemplateRequest {
    private String name;
    private String type;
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
    private Boolean isDefault;
    private Boolean enabled;
}
