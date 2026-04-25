package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CheckoutRequest {
    private Long memberId;
    private String memberPhone;
    
    @NotNull(message = "商品列表不能为空")
    private List<OrderItemRequest> items;
    
    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;
    
    private BigDecimal discountAmount;
    private Integer pointsUsed;
    private String remark;
}
