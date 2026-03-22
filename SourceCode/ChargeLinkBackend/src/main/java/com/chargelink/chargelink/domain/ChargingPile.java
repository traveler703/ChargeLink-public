package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "充电桩实体类，对应数据库中的 ChargingPile 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChargingPile {
    
    @Schema(description = "设备ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long deviceId;

    @Schema(description = "所属充电站ID", example = "1")
    private Long stationId;

    @Schema(description = "所属充电站名称（查询时关联获取，不存储）")
    private String stationName;

    @Schema(description = "设备名称", example = "快充桩A01")
    private String deviceName;

    @Schema(description = "充电桩类型", example = "fast_charging")
    private String pileType;

    @Schema(description = "功率等级(kW)", example = "7.5")
    private BigDecimal powerLevel;

    @Schema(description = "状态", example = "available")
    private String status;

    @Schema(description = "二维码内容", example = "https://example.com/qr/charging_001")
    private String qrcode;

    @Schema(description = "最后维护日期")
    private LocalDateTime lastMaintenanceDate;

    @Schema(description = "累计使用时长(小时)", example = "150.5")
    private BigDecimal cumulativeUsageHours;

    @Schema(description = "当前充电功率(kW)", example = "2.5")
    private BigDecimal currentChargingKw;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "最后更新时间")
    private LocalDateTime lastUpdated;
}