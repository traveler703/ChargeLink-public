package com.chargelink.chargelink.service.impl;

import com.chargelink.chargelink.DTO.OrderListItemDTO;
import com.chargelink.chargelink.DTO.OrderListSummaryDTO;
import com.chargelink.chargelink.domain.Payment;
import com.chargelink.chargelink.domain.SwapOrder;
import com.chargelink.chargelink.domain.RechargeOrder;
import com.chargelink.chargelink.domain.ChargingPile;
import com.chargelink.chargelink.domain.ChargingStation;
import com.chargelink.chargelink.domain.Slot;
import com.chargelink.chargelink.domain.BatterySwapCabinet;
import com.chargelink.chargelink.domain.BatteryStorageRecord;
import com.chargelink.chargelink.domain.PriceStrategy;
import com.chargelink.chargelink.mapper.*;
import com.chargelink.chargelink.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private SwapOrderMapper swapOrderMapper;

    @Autowired
    private RechargeOrderMapper rechargeOrderMapper;

    @Autowired
    private ChargingPileMapper chargingPileMapper;

    @Autowired
    private ChargingStationMapper chargingStationMapper;

    @Autowired
    private SlotMapper slotMapper;

    @Autowired
    private BatterySwapCabinetMapper batterySwapCabinetMapper;

    @Autowired
    private BatteryStorageRecordMapper batteryStorageRecordMapper;

    @Autowired
    private PriceStrategyMapper priceStrategyMapper;

    private static final DateTimeFormatter ORDER_ID_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public List<OrderListItemDTO> getUserOrderList(Long userId, String orderStatus, String serviceType) {
        try {
            log.info("获取用户订单列表, userId: {}, orderStatus: {}, serviceType: {}", userId, orderStatus, serviceType);

            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }

            // 1. 查询支付记录
            List<Payment> payments;
            if (serviceType != null && !serviceType.isEmpty()) {
                // 根据服务类型筛选
                payments = paymentMapper.getPaymentsByUserIdAndType(userId, serviceType);
            } else {
                // 查询所有类型的支付记录
                payments = paymentMapper.getPaymentsByUserId(userId);
            }

            log.info("查询到支付记录数量: {}, userId: {}", payments != null ? payments.size() : 0, userId);

            // 2. 转换为订单列表项
            List<OrderListItemDTO> orderList = new ArrayList<>();
            if (payments != null) {
                for (Payment payment : payments) {
                    log.debug("处理支付记录: paymentId={}, type={}, relatedId={}", 
                            payment.getPaymentId(), payment.getType(), payment.getRelatedId());
                    OrderListItemDTO orderItem = convertPaymentToOrderItem(payment);
                    if (orderItem != null) {
                        // 3. 根据订单状态筛选
                        if (orderStatus == null || orderStatus.isEmpty() || orderStatus.equals(orderItem.getOrderStatus())) {
                            orderList.add(orderItem);
                            log.debug("成功转换订单项: orderId={}, orderStatus={}", orderItem.getOrderId(), orderItem.getOrderStatus());
                        } else {
                            log.debug("订单状态不匹配，跳过: orderId={}, 期望状态={}, 实际状态={}", 
                                    orderItem.getOrderId(), orderStatus, orderItem.getOrderStatus());
                        }
                    } else {
                        log.warn("转换订单项失败，返回null: paymentId={}, type={}, relatedId={}", 
                                payment.getPaymentId(), payment.getType(), payment.getRelatedId());
                    }
                }
            }

            log.info("获取用户订单列表成功, userId: {}, 支付记录数: {}, 最终订单数: {}", 
                    userId, payments != null ? payments.size() : 0, orderList.size());
            return orderList;

        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户订单列表失败, userId: {}", userId, e);
            throw new RuntimeException("获取用户订单列表失败: " + e.getMessage());
        }
    }

    /**
     * 将支付记录转换为订单列表项
     */
    private OrderListItemDTO convertPaymentToOrderItem(Payment payment) {
        try {
            OrderListItemDTO orderItem = new OrderListItemDTO();
            orderItem.setPaymentId(payment.getPaymentId());
            orderItem.setAmount(payment.getAmount());
            
            // 设置支付完成时间和支付方式
            orderItem.setPaymentFinishTime(payment.getFinishTime());
            orderItem.setPaymentMethod(payment.getPaymentMethod());

            String type = payment.getType();
            orderItem.setServiceType(type);

            // 根据类型获取订单信息
            if ("swap".equals(type)) {
                return convertSwapOrderToItem(payment, orderItem);
            } else if ("recharge".equals(type)) {
                return convertRechargeOrderToItem(payment, orderItem);
            } else {
                log.warn("未知的支付类型: {}, paymentId: {}", type, payment.getPaymentId());
                return null;
            }

        } catch (Exception e) {
            log.error("转换支付记录为订单项失败, paymentId: {}", payment.getPaymentId(), e);
            return null;
        }
    }

    /**
     * 转换换电订单为订单列表项
     */
    private OrderListItemDTO convertSwapOrderToItem(Payment payment, OrderListItemDTO orderItem) {
        SwapOrder swapOrder = swapOrderMapper.getSwapOrderById(payment.getRelatedId());
        if (swapOrder == null) {
            log.error("换电订单不存在, relatedId: {}, paymentId: {}", payment.getRelatedId(), payment.getPaymentId());
            // 即使订单不存在，也返回基本信息
            orderItem.setServiceTypeName("换电");
            orderItem.setOrderId(String.valueOf(payment.getRelatedId()));
            orderItem.setOrderStatus("unknown");
            orderItem.setOrderStatusName("订单不存在");
            orderItem.setLocationName("换电柜");
            orderItem.setLocationAddress("位置信息待完善");
            return orderItem;
        }

        orderItem.setServiceTypeName("换电");
        // 电池ID
        orderItem.setBatteryId(swapOrder.getBatteryId());
        // 策略及策略详情
        orderItem.setPolicyId(swapOrder.getPolicyId());
        if (swapOrder.getPolicyId() != null) {
            try {
                PriceStrategy priceStrategy = priceStrategyMapper.getPriceStrategyById(swapOrder.getPolicyId());
                orderItem.setPriceStrategy(priceStrategy);
            } catch (Exception e) {
                log.warn("获取换电订单计费策略失败, policyId: {}, orderId: {}", swapOrder.getPolicyId(), swapOrder.getOrderId(), e);
            }
        }
        orderItem.setOrderId(formatOrderId(swapOrder.getOrderId(), swapOrder.getStartTime(), "swap"));
        orderItem.setOrderStatus(swapOrder.getOrderStatus());
        orderItem.setOrderStatusName(getOrderStatusName(swapOrder.getOrderStatus()));
        orderItem.setStartTime(swapOrder.getStartTime());
        orderItem.setEndTime(swapOrder.getEndTime());

        // 获取换电柜位置信息
        // 通过电池ID查找最近的存储记录，获取slot，再找到cabinet和station
        if (swapOrder.getBatteryId() != null) {
            try {
                // 查找该电池在订单开始时间附近的存储记录
                List<BatteryStorageRecord> records = batteryStorageRecordMapper.getStorageRecordsByBatteryId(swapOrder.getBatteryId());
                BatteryStorageRecord relevantRecord = null;
                if (records != null && !records.isEmpty()) {
                    // 找到在订单开始时间之前最近的存储记录
                    for (BatteryStorageRecord record : records) {
                        if (record.getStoredTime() != null && 
                            record.getStoredTime().isBefore(swapOrder.getStartTime()) &&
                            (relevantRecord == null || record.getStoredTime().isAfter(relevantRecord.getStoredTime()))) {
                            relevantRecord = record;
                        }
                    }
                }
                
                if (relevantRecord != null && relevantRecord.getSlotId() != null) {
                    Slot slot = slotMapper.getSlotById(relevantRecord.getSlotId());
                    if (slot != null && slot.getCabinetId() != null) {
                        BatterySwapCabinet cabinet = batterySwapCabinetMapper.getBatterySwapCabinetById(slot.getCabinetId());
                        if (cabinet != null) {
                            orderItem.setLocationName(cabinet.getDeviceName() != null ? cabinet.getDeviceName() : "换电柜");
                            if (cabinet.getStationId() != null) {
                                ChargingStation station = chargingStationMapper.getChargingStationById(cabinet.getStationId());
                                if (station != null) {
                                    orderItem.setLocationAddress(buildAddress(station));
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("获取换电订单位置信息失败, orderId: {}", swapOrder.getOrderId(), e);
            }
        }

        if (orderItem.getLocationName() == null) {
            orderItem.setLocationName("换电柜");
            orderItem.setLocationAddress("位置信息待完善");
        }

        return orderItem;
    }

    /**
     * 转换充电订单为订单列表项
     */
    private OrderListItemDTO convertRechargeOrderToItem(Payment payment, OrderListItemDTO orderItem) {
        RechargeOrder rechargeOrder = rechargeOrderMapper.getRechargeOrderById(payment.getRelatedId());
        if (rechargeOrder == null) {
            log.error("充电订单不存在, relatedId: {}, paymentId: {}", payment.getRelatedId(), payment.getPaymentId());
            // 即使订单不存在，也返回基本信息
            orderItem.setServiceTypeName("充电");
            orderItem.setOrderId(String.valueOf(payment.getRelatedId()));
            orderItem.setOrderStatus("unknown");
            orderItem.setOrderStatusName("订单不存在");
            orderItem.setLocationName("充电站");
            orderItem.setLocationAddress("位置信息待完善");
            return orderItem;
        }

        orderItem.setServiceTypeName("充电");
        // 充电桩ID
        orderItem.setPileId(rechargeOrder.getPileId());
        // 用电量：如果数据库中有值且不为0，使用数据库中的值；否则计算
        BigDecimal powerUsed = rechargeOrder.getPowerUsed();
        if (powerUsed == null || powerUsed.compareTo(BigDecimal.ZERO) <= 0) {
            // 数据库中没有值或为0，需要计算
            if (rechargeOrder.getPileId() != null && rechargeOrder.getStartTime() != null) {
                try {
                    ChargingPile chargingPile = chargingPileMapper.getChargingPileById(rechargeOrder.getPileId());
                    if (chargingPile != null && chargingPile.getPowerLevel() != null) {
                        // 计算使用时间
                        LocalDateTime endTime = rechargeOrder.getEndTime() != null ? rechargeOrder.getEndTime() : LocalDateTime.now();
                        Duration duration = Duration.between(rechargeOrder.getStartTime(), endTime);
                        
                        // 如果时间差为负或零，跳过计算
                        if (!duration.isNegative() && !duration.isZero()) {
                            // 转换为小时（使用秒数计算，更精确）
                            long seconds = duration.getSeconds();
                            BigDecimal hoursDecimal = BigDecimal.valueOf(seconds)
                                    .divide(BigDecimal.valueOf(3600), 4, RoundingMode.HALF_UP);
                            
                            // 计算消耗电量 = 使用时间（小时） × 功率（kW）
                            BigDecimal powerLevel = chargingPile.getPowerLevel();
                            powerUsed = powerLevel.multiply(hoursDecimal)
                                    .setScale(2, RoundingMode.HALF_UP);
                            
                            log.debug("订单 {} 计算消耗电量: {} kWh (使用时间: {} 小时, 功率: {} kW)", 
                                    rechargeOrder.getOrderId(), powerUsed, hoursDecimal, powerLevel);
                        }
                    }
                } catch (Exception e) {
                    log.warn("计算充电订单消耗电量失败, orderId: {}", rechargeOrder.getOrderId(), e);
                }
            }
        } else {
            log.debug("订单 {} 使用数据库中的消耗电量值: {} kWh", rechargeOrder.getOrderId(), powerUsed);
        }
        orderItem.setPowerUsed(powerUsed);
        // 策略及策略详情
        orderItem.setPolicyId(rechargeOrder.getPolicyId());
        if (rechargeOrder.getPolicyId() != null) {
            try {
                PriceStrategy priceStrategy = priceStrategyMapper.getPriceStrategyById(rechargeOrder.getPolicyId());
                orderItem.setPriceStrategy(priceStrategy);
            } catch (Exception e) {
                log.warn("获取充电订单计费策略失败, policyId: {}, orderId: {}", rechargeOrder.getPolicyId(), rechargeOrder.getOrderId(), e);
            }
        }
        orderItem.setOrderId(formatOrderId(rechargeOrder.getOrderId(), rechargeOrder.getStartTime(), "recharge"));
        orderItem.setOrderStatus(rechargeOrder.getOrderStatus());
        orderItem.setOrderStatusName(getOrderStatusName(rechargeOrder.getOrderStatus()));
        orderItem.setStartTime(rechargeOrder.getStartTime());
        orderItem.setEndTime(rechargeOrder.getEndTime());

        // 获取充电站位置信息
        if (rechargeOrder.getPileId() != null) {
            ChargingPile chargingPile = chargingPileMapper.getChargingPileById(rechargeOrder.getPileId());
            if (chargingPile != null && chargingPile.getStationId() != null) {
                ChargingStation station = chargingStationMapper.getChargingStationById(chargingPile.getStationId());
                if (station != null) {
                    orderItem.setLocationName(station.getStationName());
                    orderItem.setLocationAddress(buildAddress(station));
                }
            }
        }

        if (orderItem.getLocationName() == null) {
            orderItem.setLocationName("充电站");
            orderItem.setLocationAddress("位置信息待完善");
        }

        return orderItem;
    }

    /**
     * 格式化订单ID
     */
    private String formatOrderId(Long orderId, LocalDateTime startTime, String serviceType) {
        if (startTime != null) {
            String dateStr = startTime.format(ORDER_ID_FORMATTER);
            String prefix;

            // 根据服务类型添加前缀
            switch (serviceType) {
                case "swap":
                    prefix = "S"; // 换电订单前缀
                    break;
                case "recharge":
                    prefix = "C"; // 充电订单前缀
                    break;
                default:
                    prefix = "U"; // 未知类型前缀
                    break;
            }

            return prefix + dateStr + String.format("%08d", orderId);
        }
        return String.valueOf(orderId);
    }

    /**
     * 获取订单状态显示名称
     */
    private String getOrderStatusName(String status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case "charging":
                return "进行中";
            case "completed":
                return "已完成";
            case "pending_payment":
                return "待支付";
            case "cancelled":
                return "已取消";
            default:
                return status;
        }
    }

    /**
     * 构建地址字符串
     */
    private String buildAddress(ChargingStation station) {
        StringBuilder address = new StringBuilder();
        if (station.getCity() != null) {
            address.append(station.getCity());
        }
        if (station.getDistrict() != null) {
            address.append(station.getDistrict());
        }
        if (station.getLocationAddress() != null) {
            address.append(station.getLocationAddress());
        }
        return address.length() > 0 ? address.toString() : "地址信息待完善";
    }

    @Override
    public List<OrderListSummaryDTO> getUserOrderListSummary(Long userId, String orderStatus, String serviceType) {
        try {
            log.info("获取用户订单列表摘要（轻量级）, userId: {}, orderStatus: {}, serviceType: {}", userId, orderStatus, serviceType);

            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }

            // 1. 查询支付记录
            List<Payment> payments;
            if (serviceType != null && !serviceType.isEmpty()) {
                payments = paymentMapper.getPaymentsByUserIdAndType(userId, serviceType);
            } else {
                payments = paymentMapper.getPaymentsByUserId(userId);
            }

            log.info("查询到支付记录数量: {}, userId: {}", payments != null ? payments.size() : 0, userId);

            // 2. 转换为订单列表摘要（轻量级，不查询priceStrategy等重数据）
            List<OrderListSummaryDTO> orderList = new ArrayList<>();
            if (payments != null) {
                for (Payment payment : payments) {
                    OrderListSummaryDTO orderItem = convertPaymentToOrderSummary(payment);
                    if (orderItem != null) {
                        // 3. 根据订单状态筛选
                        if (orderStatus == null || orderStatus.isEmpty() || orderStatus.equals(orderItem.getOrderStatus())) {
                            orderList.add(orderItem);
                        }
                    }
                }
            }

            log.info("获取用户订单列表摘要成功, userId: {}, 支付记录数: {}, 最终订单数: {}", 
                    userId, payments != null ? payments.size() : 0, orderList.size());
            return orderList;

        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户订单列表摘要失败, userId: {}", userId, e);
            throw new RuntimeException("获取用户订单列表摘要失败: " + e.getMessage());
        }
    }

    /**
     * 将支付记录转换为订单列表摘要（轻量级，不查询priceStrategy）
     */
    private OrderListSummaryDTO convertPaymentToOrderSummary(Payment payment) {
        try {
            OrderListSummaryDTO orderItem = new OrderListSummaryDTO();
            orderItem.setAmount(payment.getAmount());
            orderItem.setPaid(payment.getFinishTime() != null); // 有完成时间表示已支付

            String type = payment.getType();
            orderItem.setServiceType(type);

            // 根据类型获取订单信息（不查询priceStrategy）
            if ("swap".equals(type)) {
                return convertSwapOrderToSummary(payment, orderItem);
            } else if ("recharge".equals(type)) {
                return convertRechargeOrderToSummary(payment, orderItem);
            } else {
                log.warn("未知的支付类型: {}, paymentId: {}", type, payment.getPaymentId());
                return null;
            }

        } catch (Exception e) {
            log.error("转换支付记录为订单摘要失败, paymentId: {}", payment.getPaymentId(), e);
            return null;
        }
    }

    /**
     * 转换换电订单为订单列表摘要（轻量级）
     */
    private OrderListSummaryDTO convertSwapOrderToSummary(Payment payment, OrderListSummaryDTO orderItem) {
        SwapOrder swapOrder = swapOrderMapper.getSwapOrderById(payment.getRelatedId());
        if (swapOrder == null) {
            log.error("换电订单不存在, relatedId: {}, paymentId: {}", payment.getRelatedId(), payment.getPaymentId());
            return null;
        }

        orderItem.setServiceTypeName("换电");
        orderItem.setOrderId(formatOrderId(swapOrder.getOrderId(), swapOrder.getStartTime(), "swap"));
        orderItem.setOrderStatus(swapOrder.getOrderStatus());
        orderItem.setOrderStatusName(getOrderStatusName(swapOrder.getOrderStatus()));
        orderItem.setStartTime(swapOrder.getStartTime());
        orderItem.setEndTime(swapOrder.getEndTime());

        // 获取换电柜位置信息（简化版，不查询priceStrategy）
        if (swapOrder.getBatteryId() != null) {
            try {
                List<BatteryStorageRecord> records = batteryStorageRecordMapper.getStorageRecordsByBatteryId(swapOrder.getBatteryId());
                BatteryStorageRecord relevantRecord = null;
                if (records != null && !records.isEmpty()) {
                    for (BatteryStorageRecord record : records) {
                        if (record.getStoredTime() != null && 
                            record.getStoredTime().isBefore(swapOrder.getStartTime()) &&
                            (relevantRecord == null || record.getStoredTime().isAfter(relevantRecord.getStoredTime()))) {
                            relevantRecord = record;
                        }
                    }
                }
                
                if (relevantRecord != null && relevantRecord.getSlotId() != null) {
                    Slot slot = slotMapper.getSlotById(relevantRecord.getSlotId());
                    if (slot != null && slot.getCabinetId() != null) {
                        BatterySwapCabinet cabinet = batterySwapCabinetMapper.getBatterySwapCabinetById(slot.getCabinetId());
                        if (cabinet != null) {
                            orderItem.setLocationName(cabinet.getDeviceName() != null ? cabinet.getDeviceName() : "换电柜");
                            if (cabinet.getStationId() != null) {
                                ChargingStation station = chargingStationMapper.getChargingStationById(cabinet.getStationId());
                                if (station != null) {
                                    orderItem.setLocationAddress(buildAddress(station));
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("获取换电订单位置信息失败, orderId: {}", swapOrder.getOrderId(), e);
            }
        }

        if (orderItem.getLocationName() == null) {
            orderItem.setLocationName("换电柜");
            orderItem.setLocationAddress("位置信息待完善");
        }

        return orderItem;
    }

    /**
     * 转换充电订单为订单列表摘要（轻量级）
     */
    private OrderListSummaryDTO convertRechargeOrderToSummary(Payment payment, OrderListSummaryDTO orderItem) {
        RechargeOrder rechargeOrder = rechargeOrderMapper.getRechargeOrderById(payment.getRelatedId());
        if (rechargeOrder == null) {
            log.error("充电订单不存在, relatedId: {}, paymentId: {}", payment.getRelatedId(), payment.getPaymentId());
            return null;
        }

        orderItem.setServiceTypeName("充电");
        orderItem.setOrderId(formatOrderId(rechargeOrder.getOrderId(), rechargeOrder.getStartTime(), "recharge"));
        orderItem.setOrderStatus(rechargeOrder.getOrderStatus());
        orderItem.setOrderStatusName(getOrderStatusName(rechargeOrder.getOrderStatus()));
        orderItem.setStartTime(rechargeOrder.getStartTime());
        orderItem.setEndTime(rechargeOrder.getEndTime());

        // 获取充电站位置信息（简化版，不查询priceStrategy和计算powerUsed）
        if (rechargeOrder.getPileId() != null) {
            ChargingPile chargingPile = chargingPileMapper.getChargingPileById(rechargeOrder.getPileId());
            if (chargingPile != null && chargingPile.getStationId() != null) {
                ChargingStation station = chargingStationMapper.getChargingStationById(chargingPile.getStationId());
                if (station != null) {
                    orderItem.setLocationName(station.getStationName());
                    orderItem.setLocationAddress(buildAddress(station));
                }
            }
        }

        if (orderItem.getLocationName() == null) {
            orderItem.setLocationName("充电站");
            orderItem.setLocationAddress("位置信息待完善");
        }

        return orderItem;
    }

    @Override
    public OrderListItemDTO getOrderDetail(String orderId) {
        try {
            log.info("获取订单详情, orderId: {}", orderId);

            if (orderId == null || orderId.isEmpty()) {
                throw new IllegalArgumentException("订单ID不能为空");
            }

            // 从格式化的订单ID中解析出原始订单ID和类型
            // 格式：C2023102600000002 或 S2023102600000002
            String prefix = orderId.substring(0, 1);
            String serviceType;
            if ("C".equals(prefix)) {
                serviceType = "recharge";
            } else if ("S".equals(prefix)) {
                serviceType = "swap";
            } else {
                throw new IllegalArgumentException("无法识别的订单ID格式: " + orderId);
            }

            // 提取原始订单ID（最后8位数字）
            String orderIdPart = orderId.substring(9); // 跳过前缀和8位日期
            Long rawOrderId = Long.parseLong(orderIdPart);

            // 根据服务类型查询订单
            Payment payment = null;
            if ("recharge".equals(serviceType)) {
                payment = paymentMapper.getPaymentByRelatedIdAndType(rawOrderId, "recharge");
            } else if ("swap".equals(serviceType)) {
                payment = paymentMapper.getPaymentByRelatedIdAndType(rawOrderId, "swap");
            }

            if (payment == null) {
                throw new RuntimeException("未找到对应的支付记录, orderId: " + orderId);
            }

            // 转换为完整的订单详情
            OrderListItemDTO orderDetail = convertPaymentToOrderItem(payment);
            if (orderDetail == null) {
                throw new RuntimeException("转换订单详情失败, orderId: " + orderId);
            }

            log.info("获取订单详情成功, orderId: {}", orderId);
            return orderDetail;

        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取订单详情失败, orderId: {}", orderId, e);
            throw new RuntimeException("获取订单详情失败: " + e.getMessage());
        }
    }
}

