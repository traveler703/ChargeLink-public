package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "创建按时长租用电池套餐请求体")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateBatteryPlanRequest {

    @Schema(description = "管理员ID", example = "1001", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long adminId;

    @Schema(description = "套餐名称", example = "标准月租套餐", requiredMode = Schema.RequiredMode.REQUIRED)
    private String planName;

    @Schema(description = "适用的电池类型ID", example = "88")
    private Long batteryTypeId;

    @Schema(description = "套餐描述", example = "30天内不限次数换电")
    private String description;

    @Schema(description = "套餐作用时长（单位：天）", example = "30", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer durationDays;

    @Schema(description = "套餐价格", example = "199.99", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal price;

    @Schema(description = "套餐状态：active(启用) 或 inactive(禁用)，不传则默认为active", example = "active")
    private String status;
}

