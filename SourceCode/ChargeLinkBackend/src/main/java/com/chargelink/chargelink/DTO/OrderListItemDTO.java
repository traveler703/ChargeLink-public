package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.chargelink.chargelink.domain.PriceStrategy;

@Schema(description = "订单列表项DTO，用于展示用户的订单信息")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderListItemDTO {

    @Schema(description = "订单ID", example = "2023102600000002")
    private String orderId;

    @Schema(description = "服务类型：swap(换电) 或 recharge(充电)", example = "swap")
    private String serviceType;

    @Schema(description = "服务类型显示名称", example = "换电")
    private String serviceTypeName;

    @Schema(description = "订单状态", example = "completed")
    private String orderStatus;

    @Schema(description = "订单状态显示名称", example = "已完成")
    private String orderStatusName;

    @Schema(description = "位置名称", example = "东方广场换电柜")
    private String locationName;

    @Schema(description = "位置地址", example = "XX市朝阳区建国路88号")
    private String locationAddress;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "金额", example = "5.00")
    private BigDecimal amount;

    @Schema(description = "支付记录ID", example = "1")
    private Long paymentId;

    @Schema(description = "充电桩ID（仅当为充电订单时有值）", example = "1")
    private Long pileId;

    @Schema(description = "电池ID（仅当为换电订单时有值）", example = "1")
    private Long batteryId;

    @Schema(description = "充电用电量（kWh，仅充电订单）", example = "15.5")
    private BigDecimal powerUsed;

    @Schema(description = "计费策略ID（仅充电/换电订单有值）", example = "1")
    private Long policyId;

    @Schema(description = "计费策略详情（根据计费策略ID查询得到，仅充电/换电订单有值）")
    private PriceStrategy priceStrategy;

    @Schema(description = "支付完成时间（支付时间）")
    private LocalDateTime paymentFinishTime;

    @Schema(description = "支付方式", example = "支付宝")
    private String paymentMethod;
}

