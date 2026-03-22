package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "更新充电套餐请求DTO")
public class UpdateChargePlanRequest {

    @Schema(description = "套餐名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "30天充电套餐")
    private String planName;

    @Schema(description = "套餐描述", example = "30天有效期，包含不限次数充电")
    private String description;

    @Schema(description = "套餐价格", requiredMode = Schema.RequiredMode.REQUIRED, example = "199.99")
    private BigDecimal price;

    @Schema(description = "有效期天数", requiredMode = Schema.RequiredMode.REQUIRED, example = "30")
    private Integer durationDays;

    @Schema(description = "套餐状态：ACTIVE(启用) 或 INACTIVE(禁用)", example = "ACTIVE")
    private String status;
}

