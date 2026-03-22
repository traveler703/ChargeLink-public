package com.chargelink.chargelink.service;

import com.chargelink.chargelink.DTO.ActiveSubscriptionDTO;
import com.chargelink.chargelink.DTO.PurchaseChargePlanResponse;
import com.chargelink.chargelink.DTO.PurchaseBatteryPlanResponse;
import java.util.List;

public interface SubscriptionService {

    /**
     * 获取用户的活跃订阅列表
     * @param userId 用户ID
     * @return 活跃订阅列表（包含套餐名、生效时间、结束时间）
     */
    List<ActiveSubscriptionDTO> getActiveSubscriptions(Long userId);

    /**
     * 用户购买充电套餐
     * @param userId 用户ID
     * @param chargePlanId 充电套餐ID
     * @return 购买响应（包含订阅信息和支付记录）
     */
    PurchaseChargePlanResponse purchaseChargePlan(Long userId, Long chargePlanId);

    /**
     * 用户购买换电套餐
     * @param userId 用户ID
     * @param batteryPlanId 换电套餐ID
     * @return 购买响应（包含订阅信息和支付记录）
     */
    PurchaseBatteryPlanResponse purchaseSwapPlan(Long userId, Long batteryPlanId);
}
