package com.chargelink.chargelink.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.SwapOrder;
import com.chargelink.chargelink.DTO.PageResult;

public interface SwapOrderService {

    List<SwapOrder> getAllSwapOrders();

    PageResult<SwapOrder> getSwapOrdersByPage(Integer currentPage, Integer pageSize);

    SwapOrder getSwapOrderById(Long orderId);

    List<SwapOrder> getSwapOrdersByUserId(Long userId);

    List<SwapOrder> getSwapOrdersByBatteryId(Long batteryId);

    List<SwapOrder> getSwapOrdersByPolicyId(Long policyId);

    List<SwapOrder> getSwapOrdersByType(String swapType);

    List<SwapOrder> getSwapOrdersByStatus(String orderStatus);

    /**
     * 根据状态分页获取换电订单列表
     * @param currentPage 当前页码（从1开始）
     * @param pageSize 每页大小
     * @param orderStatus 订单状态
     * @return 分页结果
     */
    PageResult<SwapOrder> getSwapOrdersByStatusByPage(Integer currentPage, Integer pageSize, String orderStatus);

    List<SwapOrder> getSwapOrdersByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<SwapOrder> getSwapOrdersByUserAndTimeRange(Long userId, LocalDateTime startTime, LocalDateTime endTime);

    List<SwapOrder> getSwapOrdersByBatteryAndTimeRange(Long batteryId, LocalDateTime startTime, LocalDateTime endTime);

    List<SwapOrder> getRecentSwapOrders(Long userId, int limit);

    List<SwapOrder> getSwapOrdersByBatteryHealthRange(BigDecimal minHealth, BigDecimal maxHealth);

    BigDecimal getTotalAmountByUser(Long userId);

    BigDecimal getTotalAmountByBattery(Long batteryId);

    int getSwapCountByUser(Long userId);

    int getSwapCountByBattery(Long batteryId);

    BigDecimal getAverageBatteryHealthAtSwap();

    int addSwapOrder(SwapOrder swapOrder);

    int updateSwapOrder(SwapOrder swapOrder);

    int deleteSwapOrder(Long orderId);

    int updateSwapOrderStatus(Long orderId, String orderStatus);

    int updateSwapOrderBatteryHealth(Long orderId, BigDecimal batteryHealth);

    int updateSwapOrderAmount(Long orderId, BigDecimal totalAmount);

    boolean completeSwapOrder(Long orderId, BigDecimal batteryHealth, BigDecimal totalAmount);

    boolean cancelSwapOrder(Long orderId);

    int countSwapOrdersByStatus(String orderStatus);

    boolean hasRecentSwapOrder(Long userId, int minutes);

    boolean createSwapOrder(Long userId, Long batteryId, Long policyId, String swapType);

    boolean processBatterySwap(Long userId, Long oldBatteryId, Long newBatteryId, Long policyId, String swapType);

    BigDecimal calculateSwapPrice(String swapType, BigDecimal batteryHealth, Long policyId);
}