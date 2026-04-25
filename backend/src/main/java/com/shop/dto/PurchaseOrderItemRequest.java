package com.shop.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PurchaseOrderItemRequest {
    private Long productId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private String remark;
}
