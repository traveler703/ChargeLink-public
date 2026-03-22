package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Schema(description = "用户订阅实体类，对应数据库中的 Subscription 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Subscription {
    
    @Schema(description = "订阅ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long subscriptionId;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "订阅类型", example = "monthly")
    private String subscriptionType;

    @Schema(description = "策略ID", example = "1")
    private Long policyId;

    @Schema(description = "电池套餐ID", example = "10")
    private Long batteryPlanId;

    @Schema(description = "充电套餐ID", example = "5")
    private Long chargePlanId;

    @Schema(description = "剩余次数", example = "5")
    private Integer remainingTimes;

    @Schema(description = "套餐总时长（天）", example = "30")
    private Integer totalDurationDays;

    @Schema(description = "最大次数", example = "10")
    private Integer maxTimes;

    @Schema(description = "目标ID", example = "1")
    private Long targetId;

    @Schema(description = "订阅状态", example = "active")
    private String status;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;
}