package com.chargelink.chargelink.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 充电订单支付响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RechargePaymentResponse {
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 支付URL（支付宝H5支付链接）
     */
    private String payUrl;
    
    /**
     * 支付金额
     */
    private java.math.BigDecimal amount;
}
