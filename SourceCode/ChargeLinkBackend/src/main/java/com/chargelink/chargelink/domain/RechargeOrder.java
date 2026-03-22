package com.chargelink.chargelink.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "充电订单实体类，对应数据库中的 RechargeOrder 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RechargeOrder {
    
    @Schema(description = "订单ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long orderId;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "充电桩ID", example = "1")
    private Long pileId;

    @Schema(description = "策略ID", example = "1")
    private Long policyId;

    @Schema(description = "充电套餐ID", example = "1001")
    private Long chargePlanId;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "用电量（kWh）", example = "15.5")
    private BigDecimal powerUsed;

    @Schema(description = "总金额", example = "23.25")
    private BigDecimal totalAmount;

    @Schema(description = "订单状态", example = "completed")
    private String orderStatus;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    // 关联信息（非数据库字段）
    @JsonIgnore
    @Schema(description = "用户信息")
    private User user;

    @JsonIgnore
    @Schema(description = "充电桩信息")
    private ChargingPile chargingPile;

    @JsonIgnore
    @Schema(description = "计费策略信息")
    private PriceStrategy priceStrategy;
}