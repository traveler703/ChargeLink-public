package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Schema(description = "换电柜实体类，对应数据库中的 BatterySwapCabinet 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatterySwapCabinet {
    
    @Schema(description = "设备ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long deviceId;

    @Schema(description = "所属充电站ID", example = "1")
    private Long stationId;

    @Schema(description = "所属充电站名称（查询时关联获取，不存储）")
    private String stationName;

    @Schema(description = "设备名称", example = "换电柜B01")
    private String deviceName;

    @Schema(description = "状态", example = "available")
    private String status;

    @Schema(description = "二维码内容", example = "https://example.com/qr/swap_001")
    private String qrcode;

    @Schema(description = "总槽位数量", example = "12")
    private Integer totalSlots;

    @Schema(description = "可用槽位数量", example = "8")
    private Integer availableSlots;

    @Schema(description = "最后补货时间")
    private LocalDateTime lastRestockTime;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "最后更新时间")
    private LocalDateTime lastUpdated;
}