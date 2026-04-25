package com.shop.dto;

import lombok.Data;
import java.util.List;

@Data
public class PurchaseOrderReceiveRequest {
    private List<PurchaseOrderReceiveItemRequest> items;
    private String remark;
}
