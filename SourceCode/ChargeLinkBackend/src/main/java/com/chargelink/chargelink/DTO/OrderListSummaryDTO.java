package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单列表摘要DTO - 轻量级接口，只包含列表页需要的字段
 * 用于提升列表加载性能，减少数据传输量
 */
@Schema(description = "订单列表摘要DTO，只包含列表展示所需的基本信息")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderListSummaryDTO {

    @Schema(description = "订单ID", example = "C2023102600000002")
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

    @Schema(description = "是否已支付", example = "true")
    private Boolean paid;
}

