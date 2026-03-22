package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "更新换电套餐请求DTO")
public class UpdateBatteryPlanRequest {

    @Schema(description = "套餐名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "换电月卡")
    private String planName;

    @Schema(description = "适用的电池类型ID", example = "88")
    private Long batteryTypeId;

    @Schema(description = "套餐描述", example = "30天换电套餐,无限次换电")
    private String description;

    @Schema(description = "套餐价格", requiredMode = Schema.RequiredMode.REQUIRED, example = "99.90")
    private BigDecimal price;

    @Schema(description = "有效期天数", requiredMode = Schema.RequiredMode.REQUIRED, example = "30")
    private Integer durationDays;

    @Schema(description = "最大换电次数（可选）", example = "10")
    private Integer maxSwaps;

    @Schema(description = "套餐状态：active(启用) 或 inactive(禁用)", example = "active")
    private String status;
}

