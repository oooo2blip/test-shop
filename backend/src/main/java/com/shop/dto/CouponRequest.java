package com.shop.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CouponRequest {
    private String name;
    private String code;
    private BigDecimal discountAmount;
    private BigDecimal discountPercentage;
    private BigDecimal minAmount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalQuantity;
    private Integer perUserLimit;
    private String remark;
    private List<Long> productIds;
}
