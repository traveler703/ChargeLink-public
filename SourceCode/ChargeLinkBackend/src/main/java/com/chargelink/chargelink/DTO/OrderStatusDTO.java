package com.chargelink.chargelink.DTO;

import lombok.Data;

/**
 * 订单状态响应DTO
 */
@Data
public class OrderStatusDTO {
    /**
     * 订单状态：charging, pending_payment, completed
     */
    private String status;
    
    /**
     * 订单ID（当状态为charging或pending_payment时返回，completed时为null）
     */
    private Long orderId;

    public OrderStatusDTO() {
    }

    public OrderStatusDTO(String status, Long orderId) {
        this.status = status;
        this.orderId = orderId;
    }
}

