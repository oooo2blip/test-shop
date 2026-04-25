package com.shop.dto;

import lombok.Data;
import java.util.List;

@Data
public class RoleEntityRequest {
    private String code;
    private String name;
    private String description;
    private Boolean enabled;
    private List<Long> menuIds;
}
