package com.chargelink.chargelink.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.SwapOrder;
import com.chargelink.chargelink.mapper.SwapOrderMapper;
import com.chargelink.chargelink.mapper.UserMapper;
import com.chargelink.chargelink.mapper.BatteryMapper;
import com.chargelink.chargelink.mapper.PriceStrategyMapper;
import com.chargelink.chargelink.service.SwapOrderService;
import com.chargelink.chargelink.DTO.PageResult;

@Slf4j
@Service
public class SwapOrderServiceImpl implements SwapOrderService {
    
    @Autowired
    private SwapOrderMapper swapOrderMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private BatteryMapper batteryMapper;
    
    @Autowired
    private PriceStrategyMapper priceStrategyMapper;

    @Override
    public List<SwapOrder> getAllSwapOrders() {
        try {
            log.info("获取所有换电订单");
            return swapOrderMapper.getAllSwapOrders();
        } catch (Exception e) {
            log.error("获取换电订单列表失败", e);
            throw new RuntimeException("获取换电订单列表失败: " + e.getMessage());
        }
    }

    @Override
    public PageResult<SwapOrder> getSwapOrdersByPage(Integer currentPage, Integer pageSize) {
        try {
            log.info("分页获取换电订单列表, currentPage: {}, pageSize: {}", currentPage, pageSize);
            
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
            Long total = swapOrderMapper.countAllSwapOrders();
            
            // 分页查询订单列表
            List<SwapOrder> swapOrders = swapOrderMapper.getSwapOrdersByPage(offset, pageSize);
            
            // 返回分页结果
            return new PageResult<>(swapOrders, total, currentPage, pageSize);
        } catch (Exception e) {
            log.error("分页获取换电订单列表失败, currentPage: {}, pageSize: {}", currentPage, pageSize, e);
            throw new RuntimeException("分页获取换电订单列表失败: " + e.getMessage());
        }
    }

    @Override
    public SwapOrder getSwapOrderById(Long orderId) {
        try {
            log.info("根据ID获取换电订单, orderId: {}", orderId);
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            
            SwapOrder swapOrder = swapOrderMapper.getSwapOrderById(orderId);
            if (swapOrder == null) {
                throw new RuntimeException("换电订单不存在，orderId: " + orderId);
            }
            return swapOrder;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取换电订单失败, orderId: {}", orderId, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getSwapOrdersByUserId(Long userId) {
        try {
            log.info("根据用户ID获取换电订单, userId: {}", userId);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return swapOrderMapper.getSwapOrdersByUserId(userId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据用户ID获取换电订单失败, userId: {}", userId, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getSwapOrdersByBatteryId(Long batteryId) {
        try {
            log.info("根据电池ID获取换电订单, batteryId: {}", batteryId);
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            
            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            return swapOrderMapper.getSwapOrdersByBatteryId(batteryId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据电池ID获取换电订单失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getSwapOrdersByPolicyId(Long policyId) {
        try {
            log.info("根据策略ID获取换电订单, policyId: {}", policyId);
            if (policyId == null || policyId <= 0) {
                throw new IllegalArgumentException("策略ID不能为空或小于等于0");
            }
            
            // 验证策略是否存在
            if (priceStrategyMapper.getPriceStrategyById(policyId) == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + policyId);
            }
            
            return swapOrderMapper.getSwapOrdersByPolicyId(policyId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据策略ID获取换电订单失败, policyId: {}", policyId, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getSwapOrdersByType(String swapType) {
        try {
            log.info("根据换电类型获取换电订单, swapType: {}", swapType);
            if (swapType == null || swapType.trim().isEmpty()) {
                throw new IllegalArgumentException("换电类型不能为空");
            }
            
            return swapOrderMapper.getSwapOrdersByType(swapType);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据换电类型获取换电订单失败, swapType: {}", swapType, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getSwapOrdersByStatus(String orderStatus) {
        try {
            log.info("根据状态获取换电订单, orderStatus: {}", orderStatus);
            if (orderStatus == null || orderStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("订单状态不能为空");
            }
            
            return swapOrderMapper.getSwapOrdersByStatus(orderStatus);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据状态获取换电订单失败, orderStatus: {}", orderStatus, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public PageResult<SwapOrder> getSwapOrdersByStatusByPage(Integer currentPage, Integer pageSize, String orderStatus) {
        try {
            log.info("根据状态分页获取换电订单列表, currentPage: {}, pageSize: {}, orderStatus: {}", 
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
            Long total = Long.valueOf(swapOrderMapper.countSwapOrdersByStatus(orderStatus));
            
            // 分页查询订单列表
            List<SwapOrder> swapOrders = swapOrderMapper.getSwapOrdersByStatusByPage(orderStatus, offset, pageSize);
            
            // 返回分页结果
            return new PageResult<>(swapOrders, total, currentPage, pageSize);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据状态分页获取换电订单列表失败, currentPage: {}, pageSize: {}, orderStatus: {}", 
                    currentPage, pageSize, orderStatus, e);
            throw new RuntimeException("根据状态分页获取换电订单列表失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getSwapOrdersByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("根据时间范围获取换电订单, startTime: {}, endTime: {}", startTime, endTime);
            if (startTime == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endTime == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startTime.isAfter(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }
            
            return swapOrderMapper.getSwapOrdersByTimeRange(startTime, endTime);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据时间范围获取换电订单失败, startTime: {}, endTime: {}", startTime, endTime, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getSwapOrdersByUserAndTimeRange(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("根据用户和时间范围获取换电订单, userId: {}, startTime: {}, endTime: {}", userId, startTime, endTime);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (startTime == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endTime == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startTime.isAfter(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return swapOrderMapper.getSwapOrdersByUserAndTimeRange(userId, startTime, endTime);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据用户和时间范围获取换电订单失败, userId: {}", userId, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getSwapOrdersByBatteryAndTimeRange(Long batteryId, LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("根据电池和时间范围获取换电订单, batteryId: {}, startTime: {}, endTime: {}", batteryId, startTime, endTime);
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            if (startTime == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endTime == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startTime.isAfter(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }
            
            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            return swapOrderMapper.getSwapOrdersByBatteryAndTimeRange(batteryId, startTime, endTime);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据电池和时间范围获取换电订单失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getRecentSwapOrders(Long userId, int limit) {
        try {
            log.info("获取用户最近换电订单, userId: {}, limit: {}", userId, limit);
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
            
            return swapOrderMapper.getRecentSwapOrders(userId, limit);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户最近换电订单失败, userId: {}", userId, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public List<SwapOrder> getSwapOrdersByBatteryHealthRange(BigDecimal minHealth, BigDecimal maxHealth) {
        try {
            log.info("根据电池健康度范围获取换电订单, minHealth: {}, maxHealth: {}", minHealth, maxHealth);
            if (minHealth == null || minHealth.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("最小健康度不能为空且必须大于等于0");
            }
            if (maxHealth == null || maxHealth.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("最大健康度不能为空且必须大于等于0");
            }
            if (minHealth.compareTo(maxHealth) > 0) {
                throw new IllegalArgumentException("最小健康度不能大于最大健康度");
            }
            
            return swapOrderMapper.getSwapOrdersByBatteryHealthRange(minHealth, maxHealth);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据电池健康度范围获取换电订单失败, minHealth: {}, maxHealth: {}", minHealth, maxHealth, e);
            throw new RuntimeException("获取换电订单失败: " + e.getMessage());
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
            
            return swapOrderMapper.getTotalAmountByUser(userId);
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
    public BigDecimal getTotalAmountByBattery(Long batteryId) {
        try {
            log.info("获取电池总收益, batteryId: {}", batteryId);
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            
            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            return swapOrderMapper.getTotalAmountByBattery(batteryId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取电池总收益失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("获取总收益失败: " + e.getMessage());
        }
    }

    @Override
    public int getSwapCountByUser(Long userId) {
        try {
            log.info("获取用户换电次数, userId: {}", userId);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return swapOrderMapper.getSwapCountByUser(userId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户换电次数失败, userId: {}", userId, e);
            throw new RuntimeException("获取换电次数失败: " + e.getMessage());
        }
    }

    @Override
    public int getSwapCountByBattery(Long batteryId) {
        try {
            log.info("获取电池使用次数, batteryId: {}", batteryId);
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            
            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            return swapOrderMapper.getSwapCountByBattery(batteryId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取电池使用次数失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("获取使用次数失败: " + e.getMessage());
        }
    }

    @Override
    public BigDecimal getAverageBatteryHealthAtSwap() {
        try {
            log.info("获取换电时平均电池健康度");
            return swapOrderMapper.getAverageBatteryHealthAtSwap();
        } catch (Exception e) {
            log.error("获取平均电池健康度失败", e);
            throw new RuntimeException("获取平均电池健康度失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addSwapOrder(SwapOrder swapOrder) {
        try {
            log.info("添加换电订单, userId: {}, batteryId: {}", 
                    swapOrder.getUserId(), swapOrder.getBatteryId());
            
            // 参数验证
            validateSwapOrder(swapOrder);
            
            // 验证用户是否存在
            if (userMapper.getUserById(swapOrder.getUserId()) == null) {
                throw new RuntimeException("用户不存在，userId: " + swapOrder.getUserId());
            }
            
            // 验证电池是否存在
            if (batteryMapper.getBatteryById(swapOrder.getBatteryId()) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + swapOrder.getBatteryId());
            }
            
            // 验证策略是否存在（如果提供了策略ID）
            if (swapOrder.getPolicyId() != null && 
                priceStrategyMapper.getPriceStrategyById(swapOrder.getPolicyId()) == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + swapOrder.getPolicyId());
            }
            
            // 设置默认值
            if (swapOrder.getStartTime() == null) {
                swapOrder.setStartTime(LocalDateTime.now());
            }
            if (swapOrder.getOrderStatus() == null) {
                swapOrder.setOrderStatus("pending");
            }
            if (swapOrder.getSwapType() == null) {
                swapOrder.setSwapType("normal");
            }
            if (swapOrder.getTotalAmount() == null) {
                swapOrder.setTotalAmount(BigDecimal.ZERO);
            }
            
            int result = swapOrderMapper.addSwapOrder(swapOrder);
            log.info("换电订单添加成功, orderId: {}", swapOrder.getOrderId());
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("订单参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加换电订单失败: {}", swapOrder, e);
            throw new RuntimeException("添加换电订单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateSwapOrder(SwapOrder swapOrder) {
        try {
            log.info("更新换电订单, orderId: {}", swapOrder.getOrderId());
            
            // 参数验证
            validateSwapOrder(swapOrder);
            
            // 验证订单是否存在
            SwapOrder existing = swapOrderMapper.getSwapOrderById(swapOrder.getOrderId());
            if (existing == null) {
                throw new RuntimeException("换电订单不存在，orderId: " + swapOrder.getOrderId());
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(swapOrder.getUserId()) == null) {
                throw new RuntimeException("用户不存在，userId: " + swapOrder.getUserId());
            }
            
            // 验证电池是否存在
            if (batteryMapper.getBatteryById(swapOrder.getBatteryId()) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + swapOrder.getBatteryId());
            }
            
            // 验证策略是否存在（如果提供了策略ID）
            if (swapOrder.getPolicyId() != null && 
                priceStrategyMapper.getPriceStrategyById(swapOrder.getPolicyId()) == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + swapOrder.getPolicyId());
            }
            
            int result = swapOrderMapper.updateSwapOrder(swapOrder);
            log.info("换电订单更新成功, orderId: {}", swapOrder.getOrderId());
            return result;
        } catch (Exception e) {
            log.error("更新换电订单失败, orderId: {}", swapOrder.getOrderId(), e);
            throw new RuntimeException("更新换电订单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteSwapOrder(Long orderId) {
        try {
            log.info("删除换电订单, orderId: {}", orderId);
            
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            
            // 验证订单是否存在
            SwapOrder existing = swapOrderMapper.getSwapOrderById(orderId);
            if (existing == null) {
                throw new RuntimeException("换电订单不存在，orderId: " + orderId);
            }
            
            // 检查订单状态，只有取消或完成的订单可以删除
            if ("charging".equals(existing.getOrderStatus())) {
                throw new RuntimeException("不能删除进行中的换电订单");
            }
            
            int result = swapOrderMapper.deleteSwapOrder(orderId);
            log.info("换电订单删除成功, orderId: {}", orderId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除换电订单失败, orderId: {}", orderId, e);
            throw new RuntimeException("删除换电订单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateSwapOrderStatus(Long orderId, String orderStatus) {
        try {
            log.info("更新换电订单状态, orderId: {}, orderStatus: {}", orderId, orderStatus);
            
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            if (orderStatus == null || orderStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("订单状态不能为空");
            }
            
            // 验证订单是否存在
            SwapOrder existing = swapOrderMapper.getSwapOrderById(orderId);
            if (existing == null) {
                throw new RuntimeException("换电订单不存在，orderId: " + orderId);
            }
            
            int result = swapOrderMapper.updateSwapOrderStatus(orderId, orderStatus);
            log.info("换电订单状态更新成功, orderId: {}, orderStatus: {}", orderId, orderStatus);
            return result;
        } catch (Exception e) {
            log.error("更新换电订单状态失败, orderId: {}, orderStatus: {}", orderId, orderStatus, e);
            throw new RuntimeException("更新换电订单状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateSwapOrderBatteryHealth(Long orderId, BigDecimal batteryHealth) {
        try {
            log.info("更新换电订单电池健康度, orderId: {}, batteryHealth: {}", orderId, batteryHealth);
            
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            if (batteryHealth == null || batteryHealth.compareTo(BigDecimal.ZERO) < 0 || batteryHealth.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("电池健康度不能为空且必须在0-100之间");
            }
            
            // 验证订单是否存在
            SwapOrder existing = swapOrderMapper.getSwapOrderById(orderId);
            if (existing == null) {
                throw new RuntimeException("换电订单不存在，orderId: " + orderId);
            }
            
            int result = swapOrderMapper.updateSwapOrderBatteryHealth(orderId, batteryHealth);
            log.info("换电订单电池健康度更新成功, orderId: {}", orderId);
            return result;
        } catch (Exception e) {
            log.error("更新换电订单电池健康度失败, orderId: {}", orderId, e);
            throw new RuntimeException("更新换电订单电池健康度失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateSwapOrderAmount(Long orderId, BigDecimal totalAmount) {
        try {
            log.info("更新换电订单金额, orderId: {}, totalAmount: {}", orderId, totalAmount);
            
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("总金额不能为空且必须大于等于0");
            }
            
            // 验证订单是否存在
            SwapOrder existing = swapOrderMapper.getSwapOrderById(orderId);
            if (existing == null) {
                throw new RuntimeException("换电订单不存在，orderId: " + orderId);
            }
            
            int result = swapOrderMapper.updateSwapOrderAmount(orderId, totalAmount);
            log.info("换电订单金额更新成功, orderId: {}", orderId);
            return result;
        } catch (Exception e) {
            log.error("更新换电订单金额失败, orderId: {}", orderId, e);
            throw new RuntimeException("更新换电订单金额失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean completeSwapOrder(Long orderId, BigDecimal batteryHealth, BigDecimal totalAmount) {
        try {
            log.info("完成换电订单, orderId: {}, batteryHealth: {}, totalAmount: {}", 
                    orderId, batteryHealth, totalAmount);
            
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            if (batteryHealth == null || batteryHealth.compareTo(BigDecimal.ZERO) < 0 || batteryHealth.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("电池健康度不能为空且必须在0-100之间");
            }
            if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("总金额不能为空且必须大于等于0");
            }
            
            // 验证订单是否存在
            SwapOrder existing = swapOrderMapper.getSwapOrderById(orderId);
            if (existing == null) {
                throw new RuntimeException("换电订单不存在，orderId: " + orderId);
            }
            
            // 验证订单状态
            if (!"charging".equals(existing.getOrderStatus())) {
                throw new RuntimeException("只有进行中的订单才能完成，当前状态: " + existing.getOrderStatus());
            }
            
            int result = swapOrderMapper.completeSwapOrder(orderId, batteryHealth, totalAmount);
            boolean success = result > 0;
            
            if (success) {
                log.info("换电订单完成成功, orderId: {}", orderId);
            } else {
                log.error("换电订单完成失败, orderId: {}", orderId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("完成换电订单失败, orderId: {}", orderId, e);
            throw new RuntimeException("完成换电订单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean cancelSwapOrder(Long orderId) {
        try {
            log.info("取消换电订单, orderId: {}", orderId);
            
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("订单ID不能为空或小于等于0");
            }
            
            // 验证订单是否存在
            SwapOrder existing = swapOrderMapper.getSwapOrderById(orderId);
            if (existing == null) {
                throw new RuntimeException("换电订单不存在，orderId: " + orderId);
            }
            
            // 检查订单状态
            if (!"charging".equals(existing.getOrderStatus())) {
                throw new RuntimeException("只有进行中的订单才能取消，当前状态: " + existing.getOrderStatus());
            }
            
            int result = swapOrderMapper.cancelSwapOrder(orderId);
            boolean success = result > 0;
            
            if (success) {
                log.info("换电订单取消成功, orderId: {}", orderId);
            } else {
                log.error("换电订单取消失败, orderId: {}", orderId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("取消换电订单失败, orderId: {}", orderId, e);
            throw new RuntimeException("取消换电订单失败: " + e.getMessage());
        }
    }

    @Override
    public int countSwapOrdersByStatus(String orderStatus) {
        try {
            log.info("统计换电订单数量, orderStatus: {}", orderStatus);
            
            if (orderStatus == null || orderStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("订单状态不能为空");
            }
            
            return swapOrderMapper.countSwapOrdersByStatus(orderStatus);
        } catch (Exception e) {
            log.error("统计换电订单数量失败, orderStatus: {}", orderStatus, e);
            throw new RuntimeException("统计换电订单数量失败: " + e.getMessage());
        }
    }

    @Override
    public boolean hasRecentSwapOrder(Long userId, int minutes) {
        try {
            log.info("检查用户近期是否有换电订单, userId: {}, minutes: {}", userId, minutes);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (minutes <= 0) {
                throw new IllegalArgumentException("分钟数必须大于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return swapOrderMapper.hasRecentSwapOrder(userId, minutes);
        } catch (Exception e) {
            log.error("检查近期换电订单失败, userId: {}, minutes: {}", userId, minutes, e);
            throw new RuntimeException("检查近期换电订单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean createSwapOrder(Long userId, Long batteryId, Long policyId, String swapType) {
        try {
            log.info("创建换电订单, userId: {}, batteryId: {}, policyId: {}, swapType: {}", 
                    userId, batteryId, policyId, swapType);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            
            SwapOrder swapOrder = new SwapOrder();
            swapOrder.setUserId(userId);
            swapOrder.setBatteryId(batteryId);
            swapOrder.setPolicyId(policyId);
            swapOrder.setSwapType(swapType);
            swapOrder.setStartTime(LocalDateTime.now());
            swapOrder.setOrderStatus("pending");
            swapOrder.setTotalAmount(BigDecimal.ZERO);
            
            int result = addSwapOrder(swapOrder);
            boolean success = result > 0;
            
            if (success) {
                log.info("换电订单创建成功, orderId: {}", swapOrder.getOrderId());
            } else {
                log.error("换电订单创建失败, userId: {}, batteryId: {}", userId, batteryId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("创建换电订单失败, userId: {}, batteryId: {}", userId, batteryId, e);
            throw new RuntimeException("创建换电订单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean processBatterySwap(Long userId, Long oldBatteryId, Long newBatteryId, Long policyId, String swapType) {
        try {
            log.info("处理电池更换, userId: {}, oldBatteryId: {}, newBatteryId: {}, policyId: {}, swapType: {}", 
                    userId, oldBatteryId, newBatteryId, policyId, swapType);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (newBatteryId == null || newBatteryId <= 0) {
                throw new IllegalArgumentException("新电池ID不能为空或小于等于0");
            }
            
            // 创建换电订单
            boolean success = createSwapOrder(userId, newBatteryId, policyId, swapType);
            
            if (success) {
                log.info("电池更换处理成功, userId: {}, newBatteryId: {}", userId, newBatteryId);
            } else {
                log.error("电池更换处理失败, userId: {}, newBatteryId: {}", userId, newBatteryId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("处理电池更换失败, userId: {}, newBatteryId: {}", userId, newBatteryId, e);
            throw new RuntimeException("处理电池更换失败: " + e.getMessage());
        }
    }

    @Override
    public BigDecimal calculateSwapPrice(String swapType, BigDecimal batteryHealth, Long policyId) {
        try {
            log.info("计算换电价格, swapType: {}, batteryHealth: {}, policyId: {}", swapType, batteryHealth, policyId);
            
            if (swapType == null || swapType.trim().isEmpty()) {
                throw new IllegalArgumentException("换电类型不能为空");
            }
            if (batteryHealth == null || batteryHealth.compareTo(BigDecimal.ZERO) < 0 || batteryHealth.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("电池健康度不能为空且必须在0-100之间");
            }
            
            BigDecimal basePrice = new BigDecimal("15.00"); // 基础价格
            
            // 根据换电类型调整价格
            switch (swapType) {
                case "emergency":
                    basePrice = basePrice.multiply(new BigDecimal("1.5")); // 紧急换电加价50%
                    break;
                case "premium":
                    basePrice = basePrice.multiply(new BigDecimal("1.2")); // 优质电池加价20%
                    break;
                case "discount":
                    basePrice = basePrice.multiply(new BigDecimal("0.8")); // 折扣换电降价20%
                    break;
                default:
                    // 普通换电使用基础价格
                    break;
            }
            
            // 根据电池健康度调整价格（健康度越低，价格越高）
            if (batteryHealth.compareTo(new BigDecimal("50")) < 0) {
                basePrice = basePrice.multiply(new BigDecimal("1.3")); // 健康度低于50%加价30%
            } else if (batteryHealth.compareTo(new BigDecimal("80")) < 0) {
                basePrice = basePrice.multiply(new BigDecimal("1.1")); // 健康度50-80%加价10%
            }
            
            log.info("换电价格计算完成: {}", basePrice);
            return basePrice;
        } catch (Exception e) {
            log.error("计算换电价格失败, swapType: {}, batteryHealth: {}", swapType, batteryHealth, e);
            throw new RuntimeException("计算换电价格失败: " + e.getMessage());
        }
    }

    /**
     * 验证换电订单参数
     */
    private void validateSwapOrder(SwapOrder swapOrder) {
        if (swapOrder == null) {
            throw new IllegalArgumentException("换电订单信息不能为空");
        }
        if (swapOrder.getUserId() == null || swapOrder.getUserId() <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }
        if (swapOrder.getBatteryId() == null || swapOrder.getBatteryId() <= 0) {
            throw new IllegalArgumentException("电池ID不能为空或小于等于0");
        }
    }
}