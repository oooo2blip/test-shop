package com.shop.dto;

import lombok.Data;

@Data
public class PurchaseOrderReceiveItemRequest {
    private Long itemId;
    private Integer quantity;
}
