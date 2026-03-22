package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 高峰时段数据 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "高峰时段数据")
public class PeakHourDTO {

    @Schema(description = "小时 (0-23)")
    private Integer hour;

    @Schema(description = "订单数量")
    private Long orderCount;
}
