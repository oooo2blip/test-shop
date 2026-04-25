package com.shop.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {
    private Long memberId;
    
    private String phone;
    
    @NotNull(message = "订单项不能为空")
    private List<OrderItemRequest> items;
    
    private String paymentMethod;
    
    private String remark;
}
