package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "充电套餐实体类，对应数据库中的 charge_plan 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChargePlan {

    @Schema(description = "套餐ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long planId;

    @Schema(description = "管理员ID", example = "1001", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long adminId;

    @Schema(description = "套餐名称", example = "标准充电套餐")
    private String planName;

    @Schema(description = "套餐描述", example = "有效期30天的充电套餐")
    private String description;

    @Schema(description = "套餐状态", example = "ACTIVE")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;

    @Schema(description = "有效期天数", example = "30")
    private Integer durationDays;

    @Schema(description = "价格", example = "99.99")
    private BigDecimal price;
}

