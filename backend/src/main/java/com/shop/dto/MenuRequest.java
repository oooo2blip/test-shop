package com.shop.dto;

import lombok.Data;

@Data
public class MenuRequest {
    private String name;
    private String path;
    private String component;
    private String icon;
    private Integer sort;
    private Long parentId;
    private String permission;
    private Boolean visible;
    private Boolean enabled;
}
