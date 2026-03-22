package com.chargelink.chargelink.service.impl;

import com.chargelink.chargelink.DTO.ActiveSubscriptionDTO;
import com.chargelink.chargelink.DTO.PurchaseChargePlanResponse;
import com.chargelink.chargelink.DTO.PurchaseBatteryPlanResponse;
import com.chargelink.chargelink.domain.Subscription;
import com.chargelink.chargelink.domain.ChargePlan;
import com.chargelink.chargelink.domain.BatteryPlan;
import com.chargelink.chargelink.domain.Payment;
import com.chargelink.chargelink.mapper.SubscriptionMapper;
import com.chargelink.chargelink.mapper.ChargePlanMapper;
import com.chargelink.chargelink.mapper.BatteryPlanMapper;
import com.chargelink.chargelink.mapper.PaymentMapper;
import com.chargelink.chargelink.service.SubscriptionService;
import com.chargelink.chargelink.service.AlipayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Autowired
    private ChargePlanMapper chargePlanMapper;

    @Autowired
    private BatteryPlanMapper batteryPlanMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private AlipayService alipayService;

    @Override
    public List<ActiveSubscriptionDTO> getActiveSubscriptions(Long userId) {
        try {
            log.info("获取用户活跃订阅列表, userId: {}", userId);

            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }

            // 查询用户的活跃订阅
            List<Subscription> subscriptions = subscriptionMapper.getActiveSubscriptionsByUserId(userId);
            
            // 转换为DTO
            List<ActiveSubscriptionDTO> result = new ArrayList<>();
            for (Subscription subscription : subscriptions) {
                ActiveSubscriptionDTO dto = new ActiveSubscriptionDTO();
                dto.setSubscriptionId(subscription.getSubscriptionId());
                dto.setStartTime(subscription.getStartTime());
                dto.setEndTime(subscription.getEndTime());
                
                // 根据订阅类型获取套餐名称
                String planName = null;
                if (subscription.getChargePlanId() != null) {
                    // 充电套餐
                    ChargePlan chargePlan = chargePlanMapper.getChargePlanById(subscription.getChargePlanId());
                    if (chargePlan != null) {
                        planName = chargePlan.getPlanName();
                    }
                } else if (subscription.getBatteryPlanId() != null) {
                    // 电池套餐
                    BatteryPlan batteryPlan = batteryPlanMapper.getBatteryPlanById(subscription.getBatteryPlanId());
                    if (batteryPlan != null) {
                        planName = batteryPlan.getPlanName();
                    }
                }
                
                dto.setPlanName(planName != null ? planName : "未知套餐");
                result.add(dto);
            }

            log.info("获取用户活跃订阅列表成功, userId: {}, 订阅数量: {}", userId, result.size());
            return result;

        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户活跃订阅列表失败, userId: {}", userId, e);
            throw new RuntimeException("获取用户活跃订阅列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public PurchaseChargePlanResponse purchaseChargePlan(Long userId, Long chargePlanId) {
        try {
            log.info("用户购买充电套餐, userId: {}, chargePlanId: {}", userId, chargePlanId);

            // 参数验证
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (chargePlanId == null || chargePlanId <= 0) {
                throw new IllegalArgumentException("充电套餐ID不能为空或小于等于0");
            }

            // 获取充电套餐信息
            ChargePlan chargePlan = chargePlanMapper.getChargePlanById(chargePlanId);
            if (chargePlan == null) {
                throw new RuntimeException("充电套餐不存在，chargePlanId: " + chargePlanId);
            }

            // 验证套餐状态
            if (!"ACTIVE".equalsIgnoreCase(chargePlan.getStatus())) {
                throw new RuntimeException("充电套餐未启用，无法购买");
            }

            // 检查用户是否已有相同套餐的活跃订阅
            List<Subscription> existingSubscriptions = subscriptionMapper.getActiveSubscriptionsByUserIdAndChargePlanId(userId, chargePlanId);
            LocalDateTime startTime;
            
            if (existingSubscriptions != null && !existingSubscriptions.isEmpty()) {
                // 找到最晚的结束时间
                LocalDateTime latestEndTime = existingSubscriptions.stream()
                    .map(Subscription::getEndTime)
                    .filter(endTime -> endTime != null)
                    .max(LocalDateTime::compareTo)
                    .orElse(LocalDateTime.now());
                
                // 新订阅的开始时间设为最晚的结束时间
                startTime = latestEndTime;
                log.info("用户已有相同充电套餐的活跃订阅，新订阅开始时间设为最晚结束时间: {}", startTime);
            } else {
                // 没有活跃订阅，从当前时间开始
                startTime = LocalDateTime.now();
                log.info("用户没有相同充电套餐的活跃订阅，新订阅从当前时间开始: {}", startTime);
            }

            // 创建订阅记录（状态为pending_payment，支付成功后才改为active）
            Subscription subscription = new Subscription();
            subscription.setUserId(userId);
            subscription.setSubscriptionType("charge");
            subscription.setChargePlanId(chargePlanId);
            subscription.setTotalDurationDays(chargePlan.getDurationDays());
            subscription.setStatus("pending_payment"); // 待支付状态
            subscription.setStartTime(startTime);
            
            // 计算结束时间
            if (chargePlan.getDurationDays() != null && chargePlan.getDurationDays() > 0) {
                subscription.setEndTime(startTime.plusDays(chargePlan.getDurationDays()));
            }

            int subscriptionResult = subscriptionMapper.addSubscription(subscription);
            if (subscriptionResult <= 0) {
                throw new RuntimeException("创建订阅记录失败");
            }
            log.info("订阅记录创建成功, subscriptionId: {}", subscription.getSubscriptionId());

            // 创建支付记录
            BigDecimal amount = chargePlan.getPrice() != null ? chargePlan.getPrice() : BigDecimal.ZERO;
            Payment payment = new Payment();
            payment.setUserId(userId);
            payment.setType("charge_plan");
            payment.setRelatedId(subscription.getSubscriptionId());
            payment.setAmount(amount);
            payment.setCreatedTime(LocalDateTime.now());

            int paymentResult = paymentMapper.insertPayment(payment);
            if (paymentResult <= 0) {
                throw new RuntimeException("创建支付记录失败");
            }
            log.info("支付记录创建成功, paymentId: {}, amount: {}", payment.getPaymentId(), payment.getAmount());

            // 生成支付宝支付订单号，格式: CHARGE_PLAN_{subscriptionId}_{timestamp}
            // 注意：这个格式必须与回调接口中的解析逻辑一致
            String outTradeNo = "CHARGE_PLAN_" + subscription.getSubscriptionId() + "_" + System.currentTimeMillis();
            String subject = "购买充电套餐：" + chargePlan.getPlanName();
            String body = chargePlan.getDescription() != null ? chargePlan.getDescription() : "充电套餐购买";
            
            log.info("正在创建支付宝支付URL（H5支付）...");
            log.info("订单号: {}", outTradeNo);
            log.info("订单金额: {} 元", amount);
            log.info("订单标题: {}", subject);
            
            String payUrl = alipayService.createWapPayUrl(
                    outTradeNo,
                    amount,
                    subject,
                    body
            );
            log.info("支付宝支付URL生成成功, outTradeNo: {}, payUrl长度: {}", outTradeNo, payUrl != null ? payUrl.length() : 0);

            // 构建响应
            PurchaseChargePlanResponse response = new PurchaseChargePlanResponse();
            response.setSubscription(subscription);
            response.setPayment(payment);
            response.setPayUrl(payUrl);

            log.info("套餐订单创建成功（待支付）, userId: {}, chargePlanId: {}, subscriptionId: {}, outTradeNo: {}", 
                    userId, chargePlanId, subscription.getSubscriptionId(), outTradeNo);
            return response;

        } catch (IllegalArgumentException e) {
            log.warn("购买充电套餐参数错误: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("购买充电套餐业务错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("购买充电套餐失败, userId: {}, chargePlanId: {}", userId, chargePlanId, e);
            throw new RuntimeException("购买充电套餐失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public PurchaseBatteryPlanResponse purchaseSwapPlan(Long userId, Long batteryPlanId) {
        try {
            log.info("用户购买换电套餐, userId: {}, batteryPlanId: {}", userId, batteryPlanId);

            // 参数验证
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (batteryPlanId == null || batteryPlanId <= 0) {
                throw new IllegalArgumentException("换电套餐ID不能为空或小于等于0");
            }

            // 获取换电套餐信息
            BatteryPlan batteryPlan = batteryPlanMapper.getBatteryPlanById(batteryPlanId);
            if (batteryPlan == null) {
                throw new RuntimeException("换电套餐不存在，batteryPlanId: " + batteryPlanId);
            }

            // 验证套餐状态
            if (!"active".equalsIgnoreCase(batteryPlan.getStatus())) {
                throw new RuntimeException("换电套餐未启用，无法购买");
            }

            // 检查用户是否已有相同套餐的活跃订阅
            List<Subscription> existingSubscriptions = subscriptionMapper.getActiveSubscriptionsByUserIdAndBatteryPlanId(userId, batteryPlanId);
            LocalDateTime startTime;
            
            if (existingSubscriptions != null && !existingSubscriptions.isEmpty()) {
                // 找到最晚的结束时间
                LocalDateTime latestEndTime = existingSubscriptions.stream()
                    .map(Subscription::getEndTime)
                    .filter(endTime -> endTime != null)
                    .max(LocalDateTime::compareTo)
                    .orElse(LocalDateTime.now());
                
                // 新订阅的开始时间设为最晚的结束时间
                startTime = latestEndTime;
                log.info("用户已有相同换电套餐的活跃订阅，新订阅开始时间设为最晚结束时间: {}", startTime);
            } else {
                // 没有活跃订阅，从当前时间开始
                startTime = LocalDateTime.now();
                log.info("用户没有相同换电套餐的活跃订阅，新订阅从当前时间开始: {}", startTime);
            }

            // 创建订阅记录（状态为pending_payment，支付成功后才改为active）
            Subscription subscription = new Subscription();
            subscription.setUserId(userId);
            subscription.setSubscriptionType("swap");
            subscription.setBatteryPlanId(batteryPlanId);
            subscription.setTotalDurationDays(batteryPlan.getDurationDays());
            subscription.setStatus("pending_payment"); // 待支付状态
            subscription.setStartTime(startTime);
            
            // 计算结束时间
            if (batteryPlan.getDurationDays() != null && batteryPlan.getDurationDays() > 0) {
                subscription.setEndTime(startTime.plusDays(batteryPlan.getDurationDays()));
            }

            // 如果有最大换电次数，设置剩余次数
            if (batteryPlan.getMaxSwaps() != null && batteryPlan.getMaxSwaps() > 0) {
                subscription.setMaxTimes(batteryPlan.getMaxSwaps());
                subscription.setRemainingTimes(batteryPlan.getMaxSwaps());
            }

            int subscriptionResult = subscriptionMapper.addSubscription(subscription);
            if (subscriptionResult <= 0) {
                throw new RuntimeException("创建订阅记录失败");
            }
            log.info("订阅记录创建成功, subscriptionId: {}", subscription.getSubscriptionId());

            // 创建支付记录
            BigDecimal amount = batteryPlan.getPrice() != null ? batteryPlan.getPrice() : BigDecimal.ZERO;
            Payment payment = new Payment();
            payment.setUserId(userId);
            payment.setType("battery_plan");
            payment.setRelatedId(subscription.getSubscriptionId());
            payment.setAmount(amount);
            payment.setCreatedTime(LocalDateTime.now());

            int paymentResult = paymentMapper.insertPayment(payment);
            if (paymentResult <= 0) {
                throw new RuntimeException("创建支付记录失败");
            }
            log.info("支付记录创建成功, paymentId: {}, amount: {}", payment.getPaymentId(), payment.getAmount());

            // 生成支付宝支付订单号，格式: BATTERY_PLAN_{subscriptionId}_{timestamp}
            // 注意：这个格式必须与回调接口中的解析逻辑一致
            String outTradeNo = "BATTERY_PLAN_" + subscription.getSubscriptionId() + "_" + System.currentTimeMillis();
            String subject = "购买换电套餐：" + batteryPlan.getPlanName();
            String body = batteryPlan.getDescription() != null ? batteryPlan.getDescription() : "换电套餐购买";
            
            log.info("正在创建支付宝支付URL（H5支付）...");
            log.info("订单号: {}", outTradeNo);
            log.info("订单金额: {} 元", amount);
            log.info("订单标题: {}", subject);
            
            String payUrl = alipayService.createWapPayUrl(
                    outTradeNo,
                    amount,
                    subject,
                    body
            );
            log.info("支付宝支付URL生成成功, outTradeNo: {}, payUrl长度: {}", outTradeNo, payUrl != null ? payUrl.length() : 0);

            // 构建响应
            PurchaseBatteryPlanResponse response = new PurchaseBatteryPlanResponse();
            response.setSubscription(subscription);
            response.setPayment(payment);
            response.setPayUrl(payUrl);

            log.info("套餐订单创建成功（待支付）, userId: {}, batteryPlanId: {}, subscriptionId: {}, outTradeNo: {}", 
                    userId, batteryPlanId, subscription.getSubscriptionId(), outTradeNo);
            return response;

        } catch (IllegalArgumentException e) {
            log.warn("购买换电套餐参数错误: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("购买换电套餐业务错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("购买换电套餐失败, userId: {}, batteryPlanId: {}", userId, batteryPlanId, e);
            throw new RuntimeException("购买换电套餐失败: " + e.getMessage());
        }
    }
}
