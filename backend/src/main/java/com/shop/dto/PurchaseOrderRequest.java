package com.shop.dto;

import lombok.Data;
import java.util.List;

@Data
public class PurchaseOrderRequest {
    private Long supplierId;
    private String remark;
    private List<PurchaseOrderItemRequest> items;
}
