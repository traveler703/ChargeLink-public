package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "电池实体类，对应数据库中的 Battery 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Battery {
    
    @Schema(description = "电池ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long batteryId;

    @Schema(description = "电池类型ID", example = "101")
    private Long batteryTypeId;

    @Schema(description = "电池类型名称", example = "锂电池48V20Ah")
    private String batteryType;

    @Schema(description = "生产日期", example = "2024-01-01")
    private LocalDate manufactureDate;

    @Schema(description = "采购日期", example = "2024-01-15")
    private LocalDate purchaseDate;

    @Schema(description = "初始容量(Ah)", example = "20.0")
    private BigDecimal initialCapacity;

    @Schema(description = "当前健康度百分比", example = "95.5")
    private BigDecimal currentHealthPercentage;

    @Schema(description = "总循环次数", example = "150")
    private Integer totalCycles;

    @Schema(description = "最后循环次数更新时间")
    private LocalDateTime lastCycleIncrementTime;

    @Schema(description = "电池状态", example = "in_use")
    private String status;

    @Schema(description = "最后维护日期")
    private LocalDateTime lastMaintenanceDate;
}