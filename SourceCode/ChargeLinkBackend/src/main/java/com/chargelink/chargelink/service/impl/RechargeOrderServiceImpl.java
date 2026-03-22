package com.chargelink.chargelink.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.RechargeOrder;
import com.chargelink.chargelink.domain.Subscription;
import com.chargelink.chargelink.domain.PriceStrategy;
import com.chargelink.chargelink.domain.ChargingPile;
import com.chargelink.chargelink.domain.ChargingStation;
import com.chargelink.chargelink.domain.Payment;
import com.chargelink.chargelink.DTO.PageResult;
import com.chargelink.chargelink.DTO.OrderStatusDTO;
import com.chargelink.chargelink.mapper.RechargeOrderMapper;
import com.chargelink.chargelink.mapper.UserMapper;
import com.chargelink.chargelink.mapper.ChargingPileMapper;
import com.chargelink.chargelink.mapper.PriceStrategyMapper;
import com.chargelink.chargelink.mapper.SubscriptionMapper;
import com.chargelink.chargelink.mapper.ChargingStationMapper;
import com.chargelink.chargelink.mapper.PaymentMapper;
import com.chargelink.chargelink.service.RechargeOrderService;
import com.chargelink.chargelink.service.AlipayService;
import com.chargelink.chargelink.service.UserService;
import com.chargelink.chargelink.DTO.RechargePaymentResponse;

@Slf4j
@Service
public class RechargeOrderServiceImpl implements RechargeOrderService {
    
    @Autowired
    private RechargeOrderMapper rechargeOrderMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ChargingPileMapper chargingPileMapper;
    
    @Autowired
    private PriceStrategyMapper priceStrategyMapper;
    
    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Autowired
    private ChargingStationMapper chargingStationMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private AlipayService alipayService;

    @Autowired
    private UserService userService;

    @Override
    public PageResult<RechargeOrder> getRechargeOrdersByPage(Integer currentPage, Integer pageSize) {
        try {
            log.info("分页获取充电订单列表, currentPage: {}, pageSize: {}", currentPage, pageSize);
            
            // 参数验证和默认值处理
            if (currentPage == null || currentPage < 1) {
                currentPage = 1;
            }
            if (pageSize == null || pageSize < 1) {
                pageSize = 10;
            }
            
            // 计算偏移量
            int offset = (currentPage - 1) * pageSize;
            
            // 查询总数
            Long total = rechargeOrderMapper.countAllRechargeOrders();
            
            // 分页查询订单列表
            List<RechargeOrder> rechargeOrders = rechargeOrderMapper.getRechargeOrdersByPage(offset, pageSize);
            
            // 返回分页结果
            return new PageResult<>(rechargeOrders, total, currentPage, pageSize);
        } catch (Exception e) {
            log.error("分页获取充电订单列表失败, currentPage: {}, pageSize: {}", currentPage, pageSize, e);
            throw new RuntimeException("分页获取充电订单列表失败: " + e.getMessage());
        }
    }

    @Override
    public RechargeOrder getRechargeOrderById(Long orderId) {
        try {
            log.info("根据ID获取充电订单, orderId: {}", orderId);
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            
            RechargeOrder rechargeOrder = rechargeOrderMapper.getRechargeOrderById(orderId);
            if (rechargeOrder == null) {
                throw new RuntimeException("充电订单不存在，orderId: " + orderId);
            }
            return rechargeOrder;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取充电订单失败, orderId: {}", orderId, e);
            throw new RuntimeException("获取充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<RechargeOrder> getRechargeOrdersByUserId(Long userId) {
        try {
            log.info("根据用户ID获取充电订单, userId: {}", userId);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            List<RechargeOrder> rechargeOrders = rechargeOrderMapper.getRechargeOrdersByUserId(userId);
            
            // 计算每个订单的消耗电量（仅当数据库中没有值或为0时计算，不写入数据库）
            LocalDateTime now = LocalDateTime.now();
            for (RechargeOrder order : rechargeOrders) {
                // 如果数据库中已经有值且不为0，跳过计算
                if (order.getPowerUsed() != null && order.getPowerUsed().compareTo(BigDecimal.ZERO) > 0) {
                    log.debug("订单 {} 数据库中已有消耗电量值: {} kWh，跳过计算", order.getOrderId(), order.getPowerUsed());
                    continue;
                }
                
                if (order.getPileId() != null && order.getStartTime() != null) {
                    // 获取充电桩信息
                    ChargingPile chargingPile = chargingPileMapper.getChargingPileById(order.getPileId());
                    if (chargingPile != null && chargingPile.getPowerLevel() != null) {
                        // 计算使用时间
                        LocalDateTime endTime = order.getEndTime() != null ? order.getEndTime() : now;
                        Duration duration = Duration.between(order.getStartTime(), endTime);
                        
                        // 如果时间差为负或零，跳过计算
                        if (duration.isNegative() || duration.isZero()) {
                            log.debug("订单 {} 时间无效，跳过电量计算", order.getOrderId());
                            continue;
                        }
                        
                        // 转换为小时（使用秒数计算，更精确）
                        long seconds = duration.getSeconds();
                        BigDecimal hoursDecimal = BigDecimal.valueOf(seconds)
                                .divide(BigDecimal.valueOf(3600), 4, RoundingMode.HALF_UP);
                        
                        // 计算消耗电量 = 使用时间（小时） × 功率（kW）
                        BigDecimal powerLevel = chargingPile.getPowerLevel();
                        BigDecimal calculatedPowerUsed = powerLevel.multiply(hoursDecimal)
                                .setScale(2, RoundingMode.HALF_UP);
                        
                        // 设置计算出的消耗电量（不写入数据库）
                        order.setPowerUsed(calculatedPowerUsed);
                        
                        log.debug("订单 {} 计算消耗电量: {} kWh (使用时间: {} 小时, 功率: {} kW)", 
                                order.getOrderId(), calculatedPowerUsed, hoursDecimal, powerLevel);
                    }
                }
            }
            
            return rechargeOrders;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据用户ID获取充电订单失败, userId: {}", userId, e);
            throw new RuntimeException("获取充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<RechargeOrder> getRechargeOrdersByPileId(Long pileId) {
        try {
            log.info("根据充电桩ID获取充电订单, pileId: {}", pileId);
            if (pileId == null || pileId <= 0) {
                throw new IllegalArgumentException("充电桩ID不能为空或小于等于0");
            }
            
            // 验证充电桩是否存在
            if (chargingPileMapper.getChargingPileById(pileId) == null) {
                throw new RuntimeException("充电桩不存在，pileId: " + pileId);
            }
            
            return rechargeOrderMapper.getRechargeOrdersByPileId(pileId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据充电桩ID获取充电订单失败, pileId: {}", pileId, e);
            throw new RuntimeException("获取充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<RechargeOrder> getRechargeOrdersByPolicyId(Long policyId) {
        try {
            log.info("根据策略ID获取充电订单, policyId: {}", policyId);
            if (policyId == null || policyId <= 0) {
                throw new IllegalArgumentException("策略ID不能为空或小于等于0");
            }
            
            // 验证策略是否存在
            if (priceStrategyMapper.getPriceStrategyById(policyId) == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + policyId);
            }
            
            return rechargeOrderMapper.getRechargeOrdersByPolicyId(policyId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据策略ID获取充电订单失败, policyId: {}", policyId, e);
            throw new RuntimeException("获取充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<RechargeOrder> getRechargeOrdersByStatus(String orderStatus) {
        try {
            log.info("根据状态获取充电订单, orderStatus: {}", orderStatus);
            if (orderStatus == null || orderStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("订单状态不能为空");
            }
            
            return rechargeOrderMapper.getRechargeOrdersByStatus(orderStatus);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据状态获取充电订单失败, orderStatus: {}", orderStatus, e);
            throw new RuntimeException("获取充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public PageResult<RechargeOrder> getRechargeOrdersByStatusByPage(Integer currentPage, Integer pageSize, String orderStatus) {
        try {
            log.info("根据状态分页获取充电订单列表, currentPage: {}, pageSize: {}, orderStatus: {}", 
                    currentPage, pageSize, orderStatus);
            
            // 参数验证
            if (orderStatus == null || orderStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("订单状态不能为空");
            }
            
            // 参数验证和默认值处理
            if (currentPage == null || currentPage < 1) {
                currentPage = 1;
            }
            if (pageSize == null || pageSize < 1) {
                pageSize = 10;
            }
            
            // 计算偏移量
            int offset = (currentPage - 1) * pageSize;
            
            // 查询总数
            Long total = Long.valueOf(rechargeOrderMapper.countRechargeOrdersByStatus(orderStatus));
            
            // 分页查询订单列表
            List<RechargeOrder> rechargeOrders = rechargeOrderMapper.getRechargeOrdersByStatusByPage(orderStatus, offset, pageSize);
            
            // 返回分页结果
            return new PageResult<>(rechargeOrders, total, currentPage, pageSize);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据状态分页获取充电订单列表失败, currentPage: {}, pageSize: {}, orderStatus: {}", 
                    currentPage, pageSize, orderStatus, e);
            throw new RuntimeException("根据状态分页获取充电订单列表失败: " + e.getMessage());
        }
    }

    @Override
    public List<RechargeOrder> getActiveRechargeOrders() {
        try {
            log.info("获取所有活跃充电订单");
            return rechargeOrderMapper.getActiveRechargeOrders();
        } catch (Exception e) {
            log.error("获取活跃充电订单失败", e);
            throw new RuntimeException("获取活跃充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<RechargeOrder> getCompletedRechargeOrdersByUser(Long userId) {
        try {
            log.info("获取用户已完成的充电订单, userId: {}", userId);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return rechargeOrderMapper.getCompletedRechargeOrdersByUser(userId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户已完成充电订单失败, userId: {}", userId, e);
            throw new RuntimeException("获取充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<RechargeOrder> getRecentRechargeOrders(Long userId, int limit) {
        try {
            log.info("获取用户最近充电订单, userId: {}, limit: {}", userId, limit);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (limit <= 0) {
                throw new IllegalArgumentException("限制数量必须大于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return rechargeOrderMapper.getRecentRechargeOrders(userId, limit);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户最近充电订单失败, userId: {}", userId, e);
            throw new RuntimeException("获取充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public BigDecimal getTotalPowerUsedByUser(Long userId) {
        try {
            log.info("获取用户总用电量, userId: {}", userId);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return rechargeOrderMapper.getTotalPowerUsedByUser(userId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户总用电量失败, userId: {}", userId, e);
            throw new RuntimeException("获取总用电量失败: " + e.getMessage());
        }
    }

    @Override
    public BigDecimal getTotalAmountByUser(Long userId) {
        try {
            log.info("获取用户总消费金额, userId: {}", userId);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return rechargeOrderMapper.getTotalAmountByUser(userId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户总消费金额失败, userId: {}", userId, e);
            throw new RuntimeException("获取总消费金额失败: " + e.getMessage());
        }
    }

    @Override
    public BigDecimal getTotalPowerUsedByPile(Long pileId) {
        try {
            log.info("获取充电桩总用电量, pileId: {}", pileId);
            if (pileId == null || pileId <= 0) {
                throw new IllegalArgumentException("充电桩ID不能为空或小于等于0");
            }
            
            // 验证充电桩是否存在
            if (chargingPileMapper.getChargingPileById(pileId) == null) {
                throw new RuntimeException("充电桩不存在，pileId: " + pileId);
            }
            
            return rechargeOrderMapper.getTotalPowerUsedByPile(pileId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取充电桩总用电量失败, pileId: {}", pileId, e);
            throw new RuntimeException("获取总用电量失败: " + e.getMessage());
        }
    }

    @Override
    public BigDecimal getTotalAmountByPile(Long pileId) {
        try {
            log.info("获取充电桩总收益, pileId: {}", pileId);
            if (pileId == null || pileId <= 0) {
                throw new IllegalArgumentException("充电桩ID不能为空或小于等于0");
            }
            
            // 验证充电桩是否存在
            if (chargingPileMapper.getChargingPileById(pileId) == null) {
                throw new RuntimeException("充电桩不存在，pileId: " + pileId);
            }
            
            return rechargeOrderMapper.getTotalAmountByPile(pileId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取充电桩总收益失败, pileId: {}", pileId, e);
            throw new RuntimeException("获取总收益失败: " + e.getMessage());
        }
    }

    @Override
    public int getRechargeCountByUser(Long userId) {
        try {
            log.info("获取用户充电次数, userId: {}", userId);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return rechargeOrderMapper.getRechargeCountByUser(userId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户充电次数失败, userId: {}", userId, e);
            throw new RuntimeException("获取充电次数失败: " + e.getMessage());
        }
    }

    @Override
    public int getRechargeCountByPile(Long pileId) {
        try {
            log.info("获取充电桩使用次数, pileId: {}", pileId);
            if (pileId == null || pileId <= 0) {
                throw new IllegalArgumentException("充电桩ID不能为空或小于等于0");
            }
            
            // 验证充电桩是否存在
            if (chargingPileMapper.getChargingPileById(pileId) == null) {
                throw new RuntimeException("充电桩不存在，pileId: " + pileId);
            }
            
            return rechargeOrderMapper.getRechargeCountByPile(pileId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取充电桩使用次数失败, pileId: {}", pileId, e);
            throw new RuntimeException("获取使用次数失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addRechargeOrder(RechargeOrder rechargeOrder) {
        try {
            log.info("添加充电订单, userId: {}, pileId: {}", 
                    rechargeOrder.getUserId(), rechargeOrder.getPileId());
            
            // 参数验证
            validateRechargeOrder(rechargeOrder);
            
            // 验证用户是否存在
            if (userMapper.getUserById(rechargeOrder.getUserId()) == null) {
                throw new RuntimeException("用户不存在，userId: " + rechargeOrder.getUserId());
            }
            
            // 验证充电桩是否存在
            if (chargingPileMapper.getChargingPileById(rechargeOrder.getPileId()) == null) {
                throw new RuntimeException("充电桩不存在，pileId: " + rechargeOrder.getPileId());
            }
            
            // 验证策略是否存在（如果提供了策略ID）
            if (rechargeOrder.getPolicyId() != null && 
                priceStrategyMapper.getPriceStrategyById(rechargeOrder.getPolicyId()) == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + rechargeOrder.getPolicyId());
            }
            
            // 检查是否有活跃订单
            if (rechargeOrderMapper.hasActiveRechargeOrder(rechargeOrder.getUserId(), rechargeOrder.getPileId())) {
                throw new RuntimeException("用户在该充电桩上已有活跃订单");
            }
            
            // 设置默认值
            if (rechargeOrder.getStartTime() == null) {
                rechargeOrder.setStartTime(LocalDateTime.now());
            }
            if (rechargeOrder.getOrderStatus() == null) {
                rechargeOrder.setOrderStatus("charging");
            }
            if (rechargeOrder.getPowerUsed() == null) {
                rechargeOrder.setPowerUsed(BigDecimal.ZERO);
            }
            if (rechargeOrder.getTotalAmount() == null) {
                rechargeOrder.setTotalAmount(BigDecimal.ZERO);
            }
            
            int result = rechargeOrderMapper.addRechargeOrder(rechargeOrder);
            log.info("充电订单添加成功, orderId: {}", rechargeOrder.getOrderId());
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("订单参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加充电订单失败: {}", rechargeOrder, e);
            throw new RuntimeException("添加充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public int countRechargeOrdersByStatus(String orderStatus) {
        try {
            log.info("统计充电订单数量, orderStatus: {}", orderStatus);
            
            if (orderStatus == null || orderStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("订单状态不能为空");
            }
            
            return rechargeOrderMapper.countRechargeOrdersByStatus(orderStatus);
        } catch (Exception e) {
            log.error("统计充电订单数量失败, orderStatus: {}", orderStatus, e);
            throw new RuntimeException("统计充电订单数量失败: " + e.getMessage());
        }
    }

    @Override
    public boolean hasActiveRechargeOrder(Long userId, Long pileId) {
        try {
            log.info("检查是否有活跃充电订单, userId: {}, pileId: {}", userId, pileId);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (pileId == null || pileId <= 0) {
                throw new IllegalArgumentException("充电桩ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            // 验证充电桩是否存在
            if (chargingPileMapper.getChargingPileById(pileId) == null) {
                throw new RuntimeException("充电桩不存在，pileId: " + pileId);
            }
            
            return rechargeOrderMapper.hasActiveRechargeOrder(userId, pileId);
        } catch (Exception e) {
            log.error("检查活跃充电订单失败, userId: {}, pileId: {}", userId, pileId, e);
            throw new RuntimeException("检查活跃充电订单失败: " + e.getMessage());
        }
    }

    @Override
    public OrderStatusDTO checkOrderStatus(Long userId) {
        try {
            log.info("检查用户订单状态, userId: {}", userId);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            // 查找charging或pending_payment状态的订单（按优先级：charging > pending_payment）
            RechargeOrder order = rechargeOrderMapper.getActiveOrderByUser(userId);
            
            if (order != null) {
                String status = order.getOrderStatus();
                Long orderId = order.getOrderId();
                
                // 如果找到订单，返回对应的状态和订单ID
                if ("charging".equals(status)) {
                    log.info("找到charging状态订单, orderId: {}, userId: {}", orderId, userId);
                    return new OrderStatusDTO("charging", orderId);
                } else if ("pending_payment".equals(status)) {
                    log.info("找到pending_payment状态订单, orderId: {}, userId: {}", orderId, userId);
                    return new OrderStatusDTO("pending_payment", orderId);
                }
            }
            
            // 如果没有找到charging或pending_payment状态的订单，返回completed状态
            log.info("未找到活跃订单，返回completed状态, userId: {}", userId);
            return new OrderStatusDTO("completed", null);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("检查订单状态失败, userId: {}", userId, e);
            throw new RuntimeException("检查订单状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean startRechargeOrder(Long userId, Long pileId) {
        try {
            log.info("开始充电订单, userId: {}, pileId: {}", userId, pileId);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (pileId == null || pileId <= 0) {
                throw new IllegalArgumentException("充电桩ID不能为空或小于等于0");
            }
            
            // 检查该用户是否存在pending_payment或charging状态的订单（不限定充电桩）
            RechargeOrder activeOrder = rechargeOrderMapper.getActiveOrderByUser(userId);
            if (activeOrder != null) {
                String orderStatus = activeOrder.getOrderStatus();
                if ("pending_payment".equals(orderStatus)) {
                    throw new RuntimeException("用户存在待支付的订单，无法开始新订单。订单ID: " + activeOrder.getOrderId());
                } else if ("charging".equals(orderStatus)) {
                    throw new RuntimeException("用户存在进行中的订单，无法开始新订单。订单ID: " + activeOrder.getOrderId());
                }
            }
            
            // 检查是否有活跃订单（针对特定充电桩）
            if (rechargeOrderMapper.hasActiveRechargeOrder(userId, pileId)) {
                throw new RuntimeException("用户在该充电桩上已有活跃订单");
            }

            ChargingPile chargingPile = chargingPileMapper.getChargingPileById(pileId);
            if (chargingPile == null) {
                throw new RuntimeException("充电桩不存在，pileId: " + pileId);
            }

            Subscription chargeSubscription = selectActiveChargeSubscription(userId);
            Long chargePlanId = chargeSubscription != null ? chargeSubscription.getChargePlanId() : null;

            // 确定 policy_id
            Long policyId = determinePolicyIdByLocation(chargingPile);
            
            RechargeOrder rechargeOrder = new RechargeOrder();
            rechargeOrder.setUserId(userId);
            rechargeOrder.setPileId(pileId);
            rechargeOrder.setPolicyId(policyId);
            rechargeOrder.setChargePlanId(chargePlanId);
            rechargeOrder.setStartTime(LocalDateTime.now());
            rechargeOrder.setOrderStatus("charging");
            rechargeOrder.setPowerUsed(BigDecimal.ZERO);
            rechargeOrder.setTotalAmount(BigDecimal.ZERO);
            
            int result = addRechargeOrder(rechargeOrder);
            boolean success = result > 0;
            
            if (success) {
                // 创建支付记录（开始充电时创建，amount初始为0，结束充电时再更新）
                try {
                    Payment payment = new Payment();
                    payment.setUserId(userId);
                    payment.setType("recharge");
                    payment.setRelatedId(rechargeOrder.getOrderId());
                    payment.setAmount(BigDecimal.ZERO);
                    payment.setCreatedTime(LocalDateTime.now());

                    int paymentResult = paymentMapper.insertPayment(payment);
                    if (paymentResult <= 0) {
                        throw new RuntimeException("创建充电支付记录失败");
                    }
                    log.info("充电支付记录创建成功, paymentId: {}, userId: {}, orderId: {}",
                            payment.getPaymentId(), userId, rechargeOrder.getOrderId());
                } catch (Exception e) {
                    log.error("创建充电支付记录失败, userId: {}, orderId: {}", userId, rechargeOrder.getOrderId(), e);
                    throw new RuntimeException("创建充电支付记录失败: " + e.getMessage());
                }
                
                // 更新充电桩状态为 charging
                int statusUpdateResult = chargingPileMapper.updateChargingPileStatus(pileId, "charging");
                if (statusUpdateResult > 0) {
                    log.info("充电桩状态更新成功, pileId: {}, status: charging", pileId);
                } else {
                    log.error("充电桩状态更新失败, pileId: {}", pileId);
                    throw new RuntimeException("充电桩状态更新失败，pileId: " + pileId);
                }
                
                log.info("充电订单开始成功, orderId: {}, policyId: {}", rechargeOrder.getOrderId(), policyId);
            } else {
                log.error("充电订单开始失败, userId: {}, pileId: {}", userId, pileId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("开始充电订单失败, userId: {}, pileId: {}", userId, pileId, e);
            throw new RuntimeException("开始充电订单失败: " + e.getMessage());
        }
    }
    
    private Long determinePolicyIdByLocation(ChargingPile chargingPile) {
        try {
            Long stationId = chargingPile.getStationId();
            if (stationId == null) {
                throw new RuntimeException("充电桩未关联充电站，pileId: " + chargingPile.getDeviceId());
            }

            ChargingStation station = chargingStationMapper.getChargingStationById(stationId);
            if (station == null) {
                throw new RuntimeException("充电站不存在，stationId: " + stationId);
            }

            // 记录充电站位置信息，便于调试
            log.info("查找计费策略 - 充电站信息: stationId={}, province={}, city={}, district={}", 
                    stationId, station.getProvince(), station.getCity(), station.getDistrict());

            LocalDateTime currentTime = LocalDateTime.now();
            
            // 尝试1: 精确匹配district类型（省/市/区）
            if (station.getProvince() != null && station.getCity() != null && station.getDistrict() != null) {
                PriceStrategy districtStrategy = priceStrategyMapper.getDistrictStrategy(
                        "charging_pile",
                        station.getProvince(),
                        station.getCity(),
                        station.getDistrict(),
                        currentTime
                );
                if (districtStrategy != null && districtStrategy.getPolicyId() != null) {
                    log.info("使用district类型计费策略, policyId: {}, stationId: {}", districtStrategy.getPolicyId(), stationId);
                    return districtStrategy.getPolicyId();
                } else {
                    log.warn("未找到district类型计费策略 - province={}, city={}, district={}", 
                            station.getProvince(), station.getCity(), station.getDistrict());
                }
            }

            // 尝试2: 匹配city类型（省/市）
            if (station.getProvince() != null && station.getCity() != null) {
                PriceStrategy cityStrategy = priceStrategyMapper.getCityStrategy(
                        "charging_pile",
                        station.getProvince(),
                        station.getCity(),
                        currentTime
                );
                if (cityStrategy != null && cityStrategy.getPolicyId() != null) {
                    log.info("使用city类型计费策略, policyId: {}, stationId: {}", cityStrategy.getPolicyId(), stationId);
                    return cityStrategy.getPolicyId();
                } else {
                    log.warn("未找到city类型计费策略 - province={}, city={}", 
                            station.getProvince(), station.getCity());
                }
            }

            // 尝试3: 使用default类型（通用策略，不限制位置）
            PriceStrategy defaultStrategy = priceStrategyMapper.getDefaultStrategy("charging_pile", currentTime);
            if (defaultStrategy != null && defaultStrategy.getPolicyId() != null) {
                log.info("使用default类型计费策略, policyId: {}", defaultStrategy.getPolicyId());
                return defaultStrategy.getPolicyId();
            } else {
                log.error("未找到default类型计费策略 - applicable_resource=charging_pile, type=default, status=active");
            }

            // 所有查询都失败，提供详细的错误信息
            String errorMsg = String.format(
                    "无法确定计费策略：未找到与充电站匹配或默认的计费策略。充电站信息: stationId=%d, province=%s, city=%s, district=%s。请检查数据库中是否存在符合条件的计费策略（applicable_resource='charging_pile', type为default/city/district之一, status='active'）",
                    stationId, station.getProvince(), station.getCity(), station.getDistrict()
            );
            throw new RuntimeException(errorMsg);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("确定计费策略失败, pileId: {}", chargingPile.getDeviceId(), e);
            throw new RuntimeException("确定计费策略失败: " + e.getMessage());
        }
    }

    private Subscription selectActiveChargeSubscription(Long userId) {
        try {
            List<Subscription> activeSubscriptions = subscriptionMapper.getActiveSubscriptionsByUserId(userId);
            activeSubscriptions.sort((a, b) -> {
                LocalDateTime sa = a.getStartTime();
                LocalDateTime sb = b.getStartTime();
                if (sa == null && sb == null) {
                    return 0;
                }
                if (sa == null) {
                    return 1;
                }
                if (sb == null) {
                    return -1;
                }
                return sa.compareTo(sb);
            });

            LocalDateTime now = LocalDateTime.now();
            for (Subscription subscription : activeSubscriptions) {
                if (!"charge".equals(subscription.getSubscriptionType())) {
                    continue;
                }
                if (subscription.getChargePlanId() == null) {
                    continue;
                }

                LocalDateTime calculatedEnd = calculateSubscriptionEnd(subscription);
                boolean expired = calculatedEnd == null || !calculatedEnd.isAfter(now);
                if (expired) {
                    subscriptionMapper.updateSubscriptionStatus(subscription.getSubscriptionId(), "inactive");
                    continue;
                }

                return subscription;
            }

            return null;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("选择充电订阅失败, userId: {}", userId, e);
            throw new RuntimeException("选择充电订阅失败: " + e.getMessage());
        }
    }

    private LocalDateTime calculateSubscriptionEnd(Subscription subscription) {
        LocalDateTime start = subscription.getStartTime();
        Integer durationDays = subscription.getTotalDurationDays();
        if (start != null && durationDays != null && durationDays > 0) {
            return start.plusDays(durationDays);
        }
        return subscription.getEndTime();
    }

    @Override
    @Transactional
    public boolean endRechargeOrder(Long orderId) {
        try {
            log.info("结束充电订单, orderId: {}", orderId);
            
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            
            // 获取订单信息
            RechargeOrder order = rechargeOrderMapper.getRechargeOrderById(orderId);
            if (order == null) {
                throw new RuntimeException("充电订单不存在，orderId: " + orderId);
            }
            
            // 验证订单状态
            if (!"charging".equals(order.getOrderStatus())) {
                throw new RuntimeException("只有进行中的订单才能结束");
            }
            
            // 验证开始时间
            if (order.getStartTime() == null) {
                throw new RuntimeException("订单开始时间为空，无法计算充电时间");
            }
            
            // 1. 以当前时间为结束时间
            LocalDateTime endTime = LocalDateTime.now();
            
            // 2. 通过开始时间求得充电时间（小时）
            Duration duration = Duration.between(order.getStartTime(), endTime);
            double chargingHours = duration.toSeconds() / 3600.0; // 转换为小时（保留小数）
            
            if (chargingHours < 0) {
                throw new IllegalArgumentException("结束时间不能早于开始时间");
            }
            
            // 3. 获得该订单pile_id对应的充电桩的current_charging_kw
            if (order.getPileId() == null) {
                throw new RuntimeException("订单的充电桩ID为空");
            }
            
            com.chargelink.chargelink.domain.ChargingPile chargingPile = 
                chargingPileMapper.getChargingPileById(order.getPileId());
            if (chargingPile == null) {
                throw new RuntimeException("充电桩不存在，pileId: " + order.getPileId());
            }
            
            BigDecimal currentChargingKw = chargingPile.getCurrentChargingKw();
            if (currentChargingKw == null || currentChargingKw.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("充电桩的当前充电功率无效或为零，pileId: " + order.getPileId());
            }
            
            // 4. 求得使用的电量（单位度）：充电时间（小时） * 功率（kW）= 电量（度）
            BigDecimal powerUsed = currentChargingKw.multiply(BigDecimal.valueOf(chargingHours));
            
            // 5. 根据policy_id找到该policy的rule_definition
            if (order.getPolicyId() == null) {
                throw new RuntimeException("订单的策略ID为空，无法确定计费策略");
            }
            
            PriceStrategy priceStrategy = priceStrategyMapper.getPriceStrategyById(order.getPolicyId());
            if (priceStrategy == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + order.getPolicyId());
            }
            
            String ruleDefinition = priceStrategy.getRuleDefinition();
            if (ruleDefinition == null || ruleDefinition.trim().isEmpty()) {
                throw new RuntimeException("计费策略的规则定义为空，policyId: " + order.getPolicyId());
            }
            
            // 6. 解析JSON并根据策略类型计算价格
            BigDecimal totalAmount;
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                Map<String, Object> ruleMap = objectMapper.readValue(ruleDefinition, Map.class);
                
                // 获取策略类型
                String type = (String) ruleMap.get("type");
                if (type == null) {
                    throw new RuntimeException("规则定义中缺少type字段，policyId: " + order.getPolicyId());
                }
                
                if ("standard".equals(type)) {
                    // 标准定价策略：需要根据高峰时段计算
                    totalAmount = calculateStandardPrice(ruleMap, order.getStartTime(), endTime, powerUsed, chargingHours, currentChargingKw);
                } else {
                    // 其他策略类型暂不支持，使用basePrice作为后备方案
                    Object basePriceObj = ruleMap.get("basePrice");
                    if (basePriceObj == null) {
                        throw new RuntimeException("规则定义中缺少basePrice字段或策略类型不支持，policyId: " + order.getPolicyId());
                    }
                    
                    BigDecimal basePrice;
                    if (basePriceObj instanceof Number) {
                        basePrice = BigDecimal.valueOf(((Number) basePriceObj).doubleValue());
                    } else if (basePriceObj instanceof String) {
                        basePrice = new BigDecimal((String) basePriceObj);
                    } else {
                        throw new RuntimeException("basePrice格式不正确，policyId: " + order.getPolicyId());
                    }
                    
                    if (basePrice.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new RuntimeException("basePrice必须大于0，policyId: " + order.getPolicyId());
                    }
                    
                    totalAmount = powerUsed.multiply(basePrice);
                    log.warn("使用basePrice作为后备方案计算价格，策略类型: {}, policyId: {}", type, order.getPolicyId());
                }
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                log.error("解析规则定义JSON失败, policyId: {}, ruleDefinition: {}", order.getPolicyId(), ruleDefinition, e);
                throw new RuntimeException("解析计费策略规则定义失败: " + e.getMessage());
            }
            
            log.info("结束充电订单计算完成, orderId: {}, 充电时长: {} 小时, 功率: {} kW, 电量: {} 度, 总金额: {} 元", 
                    orderId, chargingHours, currentChargingKw, powerUsed, totalAmount);
            
            boolean hasChargePlan = order.getChargePlanId() != null;
            BigDecimal billedAmount = hasChargePlan ? BigDecimal.ZERO : totalAmount;
            String orderStatus = hasChargePlan ? "completed" : "pending_payment";

            // 8. 更新订单
            int result = rechargeOrderMapper.endRechargeOrder(orderId, endTime, powerUsed, billedAmount, orderStatus);
            boolean success = result > 0;
            
            if (success) {
                // 更新支付记录的金额和完成信息（开始充电时已创建，结束充电时更新）
                try {
                    Payment existingPayment = paymentMapper.getPaymentByRelatedIdAndType(orderId, "recharge");
                    if (existingPayment == null) {
                        throw new RuntimeException("未找到对应的支付记录，orderId: " + orderId);
                    }
                    
                    // 更新金额
                    int paymentUpdateResult = paymentMapper.updatePaymentAmount(existingPayment.getPaymentId(), billedAmount);
                    if (paymentUpdateResult <= 0) {
                        throw new RuntimeException("更新充电支付记录失败");
                    }
                    
                    // 如果有套餐，订单直接完成，设置支付方式为"套餐"，完成时间为订单结束时间
                    if (hasChargePlan) {
                        int finishInfoResult = paymentMapper.updatePaymentFinishInfo(
                                existingPayment.getPaymentId(),
                                endTime,
                                "套餐"
                        );
                        if (finishInfoResult <= 0) {
                            log.warn("更新充电支付记录完成信息失败, paymentId: {}", existingPayment.getPaymentId());
                        } else {
                            log.info("充电支付记录完成信息更新成功（套餐支付）, paymentId: {}, finishTime: {}, paymentMethod: 套餐",
                                    existingPayment.getPaymentId(), endTime);
                        }
                    }
                    // 如果没有套餐，订单状态为pending_payment，等待支付宝支付，完成信息在支付回调时设置
                    
                    log.info("充电支付记录更新成功, paymentId: {}, userId: {}, orderId: {}, amount: {}",
                            existingPayment.getPaymentId(), order.getUserId(), orderId, billedAmount);
                } catch (Exception e) {
                    log.error("更新充电支付记录失败, userId: {}, orderId: {}", order.getUserId(), orderId, e);
                    throw new RuntimeException("更新充电支付记录失败: " + e.getMessage());
                }
                
                // 更新充电桩状态为 available
                int statusUpdateResult = chargingPileMapper.updateChargingPileStatus(order.getPileId(), "available");
                if (statusUpdateResult > 0) {
                    log.info("充电桩状态更新成功, pileId: {}, status: available", order.getPileId());
                } else {
                    log.error("充电桩状态更新失败, pileId: {}", order.getPileId());
                    throw new RuntimeException("充电桩状态更新失败，pileId: " + order.getPileId());
                }
                
                // 累加充电桩的累计使用时长
                try {
                    BigDecimal hoursToAdd = BigDecimal.valueOf(chargingHours);
                    int cumulativeUpdateResult = chargingPileMapper.addCumulativeUsageHours(order.getPileId(), hoursToAdd);
                    if (cumulativeUpdateResult > 0) {
                        log.info("充电桩累计使用时长更新成功, pileId: {}, 增加时长: {} 小时", order.getPileId(), hoursToAdd);
                    } else {
                        log.warn("充电桩累计使用时长更新失败, pileId: {}, 但不影响主流程", order.getPileId());
                    }
                } catch (Exception e) {
                    log.error("累加充电桩累计使用时长失败, pileId: {}, 但不影响主流程", order.getPileId(), e);
                    // 累计使用时长更新失败不影响主流程，只记录错误
                }
                
                // 增加用户积分（结束充电订单奖励3点积分）
                try {
                    boolean pointsResult = userService.addPoints(order.getUserId(), new BigDecimal("3"));
                    if (pointsResult) {
                        log.info("用户积分增加成功, userId: {}, points: 3", order.getUserId());
                    } else {
                        log.warn("用户积分增加失败, userId: {}, 但不影响主流程", order.getUserId());
                    }
                } catch (Exception e) {
                    log.error("增加用户积分失败, userId: {}, 但不影响主流程", order.getUserId(), e);
                    // 积分增加失败不影响主流程，只记录错误
                }
                
                log.info("充电订单结束成功，状态已设置为{}, orderId: {}", orderStatus, orderId);
            } else {
                log.error("充电订单结束失败, orderId: {}", orderId);
            }
            
            return success;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("结束充电订单失败, orderId: {}", orderId, e);
            throw new RuntimeException("结束充电订单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public RechargePaymentResponse payRechargeOrder(Long userId, Long orderId) {
        try {
            log.info("支付充电订单, userId: {}, orderId: {}", userId, orderId);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            // 获取订单信息
            RechargeOrder order = rechargeOrderMapper.getRechargeOrderById(orderId);
            if (order == null) {
                throw new RuntimeException("充电订单不存在，orderId: " + orderId);
            }
            
            // 验证订单是否属于该用户
            if (!order.getUserId().equals(userId)) {
                throw new RuntimeException("订单不属于该用户，userId: " + userId + ", orderId: " + orderId);
            }
            
            // 验证订单状态，只有待支付状态的订单才能支付
            if (!"pending_payment".equals(order.getOrderStatus())) {
                throw new RuntimeException("只有待支付状态的订单才能支付，当前状态: " + order.getOrderStatus());
            }
            
            // 获取支付金额
            BigDecimal amount = order.getTotalAmount();
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("订单金额无效，amount: " + amount);
            }
            
            // 生成支付宝支付订单号，格式: RECHARGE_{orderId}_{timestamp}
            String outTradeNo = "RECHARGE_" + orderId + "_" + System.currentTimeMillis();
            String subject = "充电订单支付";
            String body = "充电订单 #" + orderId + " 支付";
            
            log.info("正在创建支付宝支付URL（H5支付）...");
            log.info("订单号: {}", outTradeNo);
            log.info("订单金额: {} 元", amount);
            
            String payUrl = alipayService.createWapPayUrl(
                    outTradeNo,
                    amount,
                    subject,
                    body
            );
            log.info("支付宝支付URL生成成功, outTradeNo: {}, payUrl长度: {}", outTradeNo, payUrl != null ? payUrl.length() : 0);
            
            // 构建响应
            RechargePaymentResponse response = new RechargePaymentResponse();
            response.setOrderId(orderId);
            response.setPayUrl(payUrl);
            response.setAmount(amount);
            
            log.info("充电订单支付URL生成成功, userId: {}, orderId: {}", userId, orderId);
            return response;
            
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("支付充电订单失败, userId: {}, orderId: {}", userId, orderId, e);
            throw new RuntimeException("支付充电订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理支付逻辑
     * 目前默认返回成功，后续可以扩展接入支付宝等支付服务
     * @param order 订单信息
     * @return 支付是否成功
     */
    private boolean processPayment(RechargeOrder order) {
        // TODO: 后续可以在这里接入支付宝等支付服务
        // 例如：
        // - 调用支付宝支付接口
        // - 处理支付回调
        // - 验证支付结果等
        
        // 目前默认返回成功
        log.info("处理支付, orderId: {}, amount: {}", order.getOrderId(), order.getTotalAmount());
        return true;
    }

    /**
     * 验证充电订单参数
     */
    private void validateRechargeOrder(RechargeOrder rechargeOrder) {
        if (rechargeOrder == null) {
            throw new IllegalArgumentException("充电订单信息不能为空");
        }
        if (rechargeOrder.getUserId() == null || rechargeOrder.getUserId() <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }
        if (rechargeOrder.getPileId() == null || rechargeOrder.getPileId() <= 0) {
            throw new IllegalArgumentException("充电桩ID不能为空或小于等于0");
        }
    }

    /**
     * 计算标准定价策略的价格
     * 根据充电时间段内的高峰时段和非高峰时段分别计算价格
     * 
     * @param ruleMap 规则定义的Map
     * @param startTime 充电开始时间
     * @param endTime 充电结束时间
     * @param totalPowerUsed 总用电量（度）
     * @param totalChargingHours 总充电时长（小时）
     * @param chargingKw 充电功率（kW）
     * @return 总金额
     */
    private BigDecimal calculateStandardPrice(Map<String, Object> ruleMap, LocalDateTime startTime, 
                                              LocalDateTime endTime, BigDecimal totalPowerUsed, 
                                              double totalChargingHours, BigDecimal chargingKw) {
        try {
            // 1. 解析 basePrice 和 peakPrice
            Object basePriceObj = ruleMap.get("basePrice");
            Object peakPriceObj = ruleMap.get("peakPrice");
            
            if (basePriceObj == null) {
                throw new RuntimeException("standard 类型必须包含 basePrice 字段");
            }
            if (peakPriceObj == null) {
                throw new RuntimeException("standard 类型必须包含 peakPrice 字段");
            }
            
            BigDecimal basePrice;
            BigDecimal peakPrice;
            
            if (basePriceObj instanceof Number) {
                basePrice = BigDecimal.valueOf(((Number) basePriceObj).doubleValue());
            } else if (basePriceObj instanceof String) {
                basePrice = new BigDecimal((String) basePriceObj);
            } else {
                throw new RuntimeException("basePrice 格式不正确");
            }
            
            if (peakPriceObj instanceof Number) {
                peakPrice = BigDecimal.valueOf(((Number) peakPriceObj).doubleValue());
            } else if (peakPriceObj instanceof String) {
                peakPrice = new BigDecimal((String) peakPriceObj);
            } else {
                throw new RuntimeException("peakPrice 格式不正确");
            }
            
            if (basePrice.compareTo(BigDecimal.ZERO) <= 0 || peakPrice.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("basePrice 和 peakPrice 必须大于 0");
            }
            
            // 2. 解析 peakHours
            @SuppressWarnings("unchecked")
            List<Map<String, String>> peakHoursList = (List<Map<String, String>>) ruleMap.get("peakHours");
            if (peakHoursList == null || peakHoursList.isEmpty()) {
                throw new RuntimeException("standard 类型必须包含 peakHours 数组");
            }
            
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            List<PeakHourRange> peakRanges = new ArrayList<>();
            
            for (Map<String, String> hourRange : peakHoursList) {
                String startStr = hourRange.get("start");
                String endStr = hourRange.get("end");
                
                if (startStr == null || endStr == null) {
                    throw new RuntimeException("peakHours 中的每个时段必须包含 start 和 end 字段");
                }
                
                LocalTime peakStart = LocalTime.parse(startStr, timeFormatter);
                LocalTime peakEnd = LocalTime.parse(endStr, timeFormatter);
                
                peakRanges.add(new PeakHourRange(peakStart, peakEnd));
            }
            
            // 3. 计算高峰时段和非高峰时段的时长
            double peakHours = 0.0;
            double baseHours = 0.0;
            
            LocalDateTime current = startTime;
            while (current.isBefore(endTime)) {
                // 计算当前分钟是否在高峰时段
                LocalTime currentTime = current.toLocalTime();
                boolean isPeak = false;
                
                for (PeakHourRange range : peakRanges) {
                    if (isTimeInRange(currentTime, range.start, range.end)) {
                        isPeak = true;
                        break;
                    }
                }
                
                // 累加时长（按分钟计算，然后转换为小时）
                double minutes = 1.0 / 60.0; // 1分钟 = 1/60小时
                if (isPeak) {
                    peakHours += minutes;
                } else {
                    baseHours += minutes;
                }
                
                current = current.plusMinutes(1);
                
                // 避免无限循环
                if (Duration.between(startTime, current).toHours() > totalChargingHours + 1) {
                    break;
                }
            }
            
            // 4. 根据时长计算对应的电量
            BigDecimal peakPowerUsed = chargingKw.multiply(BigDecimal.valueOf(peakHours));
            BigDecimal basePowerUsed = chargingKw.multiply(BigDecimal.valueOf(baseHours));
            
            // 5. 计算金额
            BigDecimal peakAmount = peakPowerUsed.multiply(peakPrice);
            BigDecimal baseAmount = basePowerUsed.multiply(basePrice);
            BigDecimal totalAmount = peakAmount.add(baseAmount);
            
            log.info("标准定价策略计算: 总时长={}h, 高峰时长={}h, 基础时长={}h, 高峰电量={}度, 基础电量={}度, 高峰金额={}元, 基础金额={}元, 总金额={}元",
                    totalChargingHours, peakHours, baseHours, peakPowerUsed, basePowerUsed, peakAmount, baseAmount, totalAmount);
            
            return totalAmount;
            
        } catch (Exception e) {
            log.error("计算标准定价策略价格失败", e);
            throw new RuntimeException("计算标准定价策略价格失败: " + e.getMessage());
        }
    }
    
    /**
     * 判断时间是否在指定范围内（支持跨天）
     */
    private boolean isTimeInRange(LocalTime time, LocalTime start, LocalTime end) {
        if (start.isBefore(end) || start.equals(end)) {
            // 正常情况：start < end，例如 08:00 - 12:00
            return !time.isBefore(start) && !time.isAfter(end);
        } else {
            // 跨天情况：start > end，例如 22:00 - 06:00
            return !time.isBefore(start) || !time.isAfter(end);
        }
    }
    
    /**
     * 高峰时段范围内部类
     */
    private static class PeakHourRange {
        LocalTime start;
        LocalTime end;
        
        PeakHourRange(LocalTime start, LocalTime end) {
            this.start = start;
            this.end = end;
        }
    }
}