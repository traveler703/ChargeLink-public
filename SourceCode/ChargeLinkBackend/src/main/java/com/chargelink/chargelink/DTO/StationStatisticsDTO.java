package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 站点统计数据 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "站点统计数据")
public class StationStatisticsDTO {

    @Schema(description = "站点ID")
    private Long stationId;

    @Schema(description = "站点名称")
    private String stationName;

    @Schema(description = "总收入")
    private BigDecimal totalRevenue;

    @Schema(description = "订单数量")
    private Long orderCount;

    @Schema(description = "GPS坐标")
    private String gpsCoordinates;
}
