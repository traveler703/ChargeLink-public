package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "添加电池请求DTO")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddBatteryRequest {
    
    @Schema(description = "管理员ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long managerId;

    @Schema(description = "电池类型ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long batteryTypeId;

    @Schema(description = "电池类型", example = "锂电池48V20Ah", requiredMode = Schema.RequiredMode.REQUIRED)
    private String batteryType;

    @Schema(description = "生产日期", example = "2024-01-01", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate manufactureDate;

    @Schema(description = "采购日期", example = "2024-01-15", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate purchaseDate;

    @Schema(description = "初始容量（单位：Ah）", example = "20", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal initialCapacity;

    @Schema(description = "当前健康度百分比（0-100）", example = "95.5", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal currentHealthPercentage;
}

