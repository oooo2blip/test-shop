package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PointsAdjustmentRequest {
    @NotNull(message = "会员ID不能为空")
    private Long memberId;
    
    @NotNull(message = "积分数值不能为空")
    private Integer points;
    
    @NotBlank(message = "调整原因不能为空")
    private String reason;
}
