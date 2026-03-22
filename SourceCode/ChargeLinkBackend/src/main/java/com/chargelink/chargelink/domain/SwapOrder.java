package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "换电订单实体类，对应数据库中的 swaporder 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SwapOrder {
    
    @Schema(description = "订单ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long orderId;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "电池ID", example = "1")
    private Long batteryId;

    @Schema(description = "策略ID", example = "1")
    private Long policyId;

    @Schema(description = "电池套餐ID", example = "10")
    private Long batteryPlanId;

    @Schema(description = "换电类型", example = "normal")
    private String swapType;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "换电开始时的电池健康度", example = "85.5")
    private BigDecimal beginBatteryHealth;

    @Schema(description = "换电结束后的电池健康度", example = "83.0")
    private BigDecimal afterBatteryHealth;

    @Schema(description = "总金额", example = "15.00")
    private BigDecimal totalAmount;

    @Schema(description = "订单状态", example = "completed")
    private String orderStatus;

    // 关联信息（非数据库字段）
    @Schema(description = "用户信息")
    private User user;

    @Schema(description = "电池信息")
    private Battery battery;

    @Schema(description = "计费策略信息")
    private PriceStrategy priceStrategy;
}