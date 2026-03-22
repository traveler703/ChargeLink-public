package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 订单趋势数据 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "订单趋势数据")
public class OrderTrendDTO {

    @Schema(description = "日期 (yyyy-MM-dd)")
    private String date;

    @Schema(description = "订单数量")
    private Long orderCount;

    @Schema(description = "总收入")
    private BigDecimal totalRevenue;
}
