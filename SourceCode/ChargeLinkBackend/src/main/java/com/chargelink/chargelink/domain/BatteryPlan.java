package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "换电套餐实体类，对应数据库中的 battery_plan 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatteryPlan {

    @Schema(description = "套餐ID（主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long planId;

    @Schema(description = "创建管理员ID", example = "1001")
    private Long adminId;

    @Schema(description = "套餐名称", example = "标准月度套餐")
    private String planName;

    @Schema(description = "适用的电池类型ID", example = "88")
    private Long batteryTypeId;

    @Schema(description = "套餐描述", example = "30天内不限次数换电")
    private String description;

    @Schema(description = "状态: active-生效, inactive-失效", example = "active")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;

    @Schema(description = "作用时长(天)", example = "30")
    private Integer durationDays;

    @Schema(description = "价格", example = "199.99")
    private BigDecimal price;

    @Schema(description = "最大换电次数(可选)", example = "10")
    private Integer maxSwaps;

    @Schema(description = "套餐类型", example = "standard")
    private String planType;
}

