package com.chargelink.chargelink.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.RechargeOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RechargeOrderMapper {
    
    RechargeOrder getRechargeOrderById(Long orderId);
    
    List<RechargeOrder> getRechargeOrdersByUserId(Long userId);
    
    List<RechargeOrder> getRechargeOrdersByPileId(Long pileId);
    
    List<RechargeOrder> getRechargeOrdersByPolicyId(Long policyId);
    
    List<RechargeOrder> getRechargeOrdersByStatus(String orderStatus);
    
    List<RechargeOrder> getActiveRechargeOrders();
    
    List<RechargeOrder> getCompletedRechargeOrdersByUser(Long userId);
    
    List<RechargeOrder> getRecentRechargeOrders(@Param("userId") Long userId, @Param("limit") int limit);
    
    BigDecimal getTotalPowerUsedByUser(Long userId);
    
    BigDecimal getTotalAmountByUser(Long userId);
    
    BigDecimal getTotalPowerUsedByPile(Long pileId);
    
    BigDecimal getTotalAmountByPile(Long pileId);
    
    int getRechargeCountByUser(Long userId);
    
    int getRechargeCountByPile(Long pileId);
    
    int addRechargeOrder(RechargeOrder rechargeOrder);
    
    int endRechargeOrder(@Param("orderId") Long orderId,
                         @Param("endTime") LocalDateTime endTime,
                         @Param("powerUsed") BigDecimal powerUsed,
                         @Param("totalAmount") BigDecimal totalAmount,
                         @Param("orderStatus") String orderStatus);
    
    /**
     * 更新订单状态为已完成（支付成功）
     * @param orderId 订单ID
     * @return 影响行数
     */
    int updateOrderStatusToCompleted(@Param("orderId") Long orderId);

    
    int countRechargeOrdersByStatus(String orderStatus);
    
    boolean hasActiveRechargeOrder(@Param("userId") Long userId, @Param("pileId") Long pileId);
    
    /**
     * 查找用户的订单（按优先级：charging > pending_payment）
     * 优先查找charging状态的订单，如果没有则查找pending_payment状态的订单
     * @param userId 用户ID
     * @return 订单信息，如果没找到charging或pending_payment状态的订单则返回null
     */
    RechargeOrder getActiveOrderByUser(@Param("userId") Long userId);
    
    /**
     * 分页查询充电订单
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 订单列表
     */
    List<RechargeOrder> getRechargeOrdersByPage(@Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 获取充电订单总数
     * @return 订单总数
     */
    Long countAllRechargeOrders();

    /**
     * 根据状态分页查询充电订单
     * @param orderStatus 订单状态
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 订单列表
     */
    List<RechargeOrder> getRechargeOrdersByStatusByPage(@Param("orderStatus") String orderStatus, @Param("offset") int offset, @Param("limit") int limit);
}