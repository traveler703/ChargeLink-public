package com.chargelink.chargelink.service;

import com.chargelink.chargelink.DTO.OrderListItemDTO;
import com.chargelink.chargelink.DTO.OrderListSummaryDTO;
import java.util.List;

public interface PaymentService {

    /**
     * 获取用户的订单列表（完整数据，包含详情信息）
     * @param userId 用户ID
     * @param orderStatus 订单状态筛选：charging(进行中)、pending_payment(等待支付)、completed(已完成)、null(全部)
     * @param serviceType 服务类型筛选：swap(换电)、recharge(充电)、null(全部)
     * @return 订单列表（完整数据）
     */
    List<OrderListItemDTO> getUserOrderList(Long userId, String orderStatus, String serviceType);

    /**
     * 获取用户的订单列表摘要（轻量级，只包含列表页需要的字段）
     * 用于提升列表加载性能，减少数据传输量
     * @param userId 用户ID
     * @param orderStatus 订单状态筛选：charging(进行中)、pending_payment(等待支付)、completed(已完成)、null(全部)
     * @param serviceType 服务类型筛选：swap(换电)、recharge(充电)、null(全部)
     * @return 订单列表摘要（轻量级数据）
     */
    List<OrderListSummaryDTO> getUserOrderListSummary(Long userId, String orderStatus, String serviceType);

    /**
     * 获取订单详情（根据订单ID）
     * @param orderId 订单ID（格式化的订单ID，如 C2023102600000002）
     * @return 订单详情
     */
    OrderListItemDTO getOrderDetail(String orderId);
}

