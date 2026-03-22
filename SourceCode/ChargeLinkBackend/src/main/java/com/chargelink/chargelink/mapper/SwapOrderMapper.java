package com.chargelink.chargelink.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.SwapOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SwapOrderMapper {
    
    List<SwapOrder> getAllSwapOrders();
    
    SwapOrder getSwapOrderById(Long orderId);
    
    List<SwapOrder> getSwapOrdersByUserId(Long userId);
    
    List<SwapOrder> getSwapOrdersByBatteryId(Long batteryId);
    
    List<SwapOrder> getSwapOrdersByPolicyId(Long policyId);
    
    List<SwapOrder> getSwapOrdersByType(String swapType);
    
    List<SwapOrder> getSwapOrdersByStatus(String orderStatus);
    
    List<SwapOrder> getSwapOrdersByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    List<SwapOrder> getSwapOrdersByUserAndTimeRange(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    List<SwapOrder> getSwapOrdersByBatteryAndTimeRange(@Param("batteryId") Long batteryId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    List<SwapOrder> getRecentSwapOrders(@Param("userId") Long userId, @Param("limit") int limit);
    
    List<SwapOrder> getSwapOrdersByBatteryHealthRange(@Param("minHealth") BigDecimal minHealth, @Param("maxHealth") BigDecimal maxHealth);
    
    BigDecimal getTotalAmountByUser(Long userId);
    
    BigDecimal getTotalAmountByBattery(Long batteryId);
    
    int getSwapCountByUser(Long userId);
    
    int getSwapCountByBattery(Long batteryId);
    
    BigDecimal getAverageBatteryHealthAtSwap();
    
    int addSwapOrder(SwapOrder swapOrder);
    
    int updateSwapOrder(SwapOrder swapOrder);
    
    int deleteSwapOrder(Long orderId);
    
    int updateSwapOrderStatus(@Param("orderId") Long orderId, @Param("orderStatus") String orderStatus);
    
    int updateSwapOrderBatteryHealth(@Param("orderId") Long orderId, @Param("batteryHealth") BigDecimal batteryHealth);
    
    int updateSwapOrderAmount(@Param("orderId") Long orderId, @Param("totalAmount") BigDecimal totalAmount);
    
    int completeSwapOrder(@Param("orderId") Long orderId, @Param("batteryHealth") BigDecimal batteryHealth, @Param("totalAmount") BigDecimal totalAmount);
    
    int cancelSwapOrder(@Param("orderId") Long orderId);

    int countSwapOrdersByStatus(String orderStatus);

    boolean hasRecentSwapOrder(@Param("userId") Long userId, @Param("minutes") int minutes);

    /**
     * 分页查询换电订单
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 订单列表
     */
    List<SwapOrder> getSwapOrdersByPage(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 获取换电订单总数
     * @return 订单总数
     */
    Long countAllSwapOrders();

    /**
     * 根据状态分页查询换电订单
     * @param orderStatus 订单状态
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 订单列表
     */
    List<SwapOrder> getSwapOrdersByStatusByPage(@Param("orderStatus") String orderStatus, @Param("offset") int offset, @Param("limit") int limit);
}