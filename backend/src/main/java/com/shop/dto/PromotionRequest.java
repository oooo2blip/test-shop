package com.shop.dto;

import com.shop.entity.PromotionType;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PromotionRequest {
    private String name;
    private PromotionType type;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal minAmount;
    private BigDecimal discountAmount;
    private BigDecimal discountPercentage;
    private BigDecimal specialPrice;
    private Integer maxUses;
    private String remark;
    private List<Long> productIds;
}
