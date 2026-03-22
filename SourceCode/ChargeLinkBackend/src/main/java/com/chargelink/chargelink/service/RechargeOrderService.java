package com.chargelink.chargelink.service;

import java.math.BigDecimal;
import java.util.List;
import com.chargelink.chargelink.domain.RechargeOrder;
import com.chargelink.chargelink.DTO.PageResult;
import com.chargelink.chargelink.DTO.OrderStatusDTO;
import com.chargelink.chargelink.DTO.RechargePaymentResponse;

public interface RechargeOrderService {

    /**
     * 分页获取充电订单列表
     * @param currentPage 当前页码（从1开始）
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<RechargeOrder> getRechargeOrdersByPage(Integer currentPage, Integer pageSize);

    RechargeOrder getRechargeOrderById(Long orderId);

    List<RechargeOrder> getRechargeOrdersByUserId(Long userId);

    List<RechargeOrder> getRechargeOrdersByPileId(Long pileId);

    List<RechargeOrder> getRechargeOrdersByPolicyId(Long policyId);

    List<RechargeOrder> getRechargeOrdersByStatus(String orderStatus);

    /**
     * 根据状态分页获取充电订单列表
     * @param currentPage 当前页码（从1开始）
     * @param pageSize 每页大小
     * @param orderStatus 订单状态
     * @return 分页结果
     */
    PageResult<RechargeOrder> getRechargeOrdersByStatusByPage(Integer currentPage, Integer pageSize, String orderStatus);

    List<RechargeOrder> getActiveRechargeOrders();

    List<RechargeOrder> getCompletedRechargeOrdersByUser(Long userId);

    List<RechargeOrder> getRecentRechargeOrders(Long userId, int limit);

    BigDecimal getTotalPowerUsedByUser(Long userId);

    BigDecimal getTotalAmountByUser(Long userId);

    BigDecimal getTotalPowerUsedByPile(Long pileId);

    BigDecimal getTotalAmountByPile(Long pileId);

    int getRechargeCountByUser(Long userId);

    int getRechargeCountByPile(Long pileId);

    int addRechargeOrder(RechargeOrder rechargeOrder);


    int countRechargeOrdersByStatus(String orderStatus);

    boolean hasActiveRechargeOrder(Long userId, Long pileId);
    
    /**
     * 检查用户的订单状态
     * 优先返回charging状态和订单ID，如果没有则返回pending_payment状态和订单ID
     * 如果都没有则返回completed状态
     * @param userId 用户ID
     * @return 订单状态信息
     */
    OrderStatusDTO checkOrderStatus(Long userId);

    boolean startRechargeOrder(Long userId, Long pileId);

    boolean endRechargeOrder(Long orderId);
    
    /**
     * 支付充电订单
     * 接入支付宝H5支付，返回支付URL
     * @param userId 用户ID
     * @param orderId 订单ID
     * @return 包含payUrl的支付响应
     */
    RechargePaymentResponse payRechargeOrder(Long userId, Long orderId);
}
