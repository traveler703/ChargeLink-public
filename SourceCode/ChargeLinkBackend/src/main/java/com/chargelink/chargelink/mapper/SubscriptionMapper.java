package com.chargelink.chargelink.mapper;

import java.util.List;
import com.chargelink.chargelink.domain.Subscription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SubscriptionMapper {
    
    /**
     * 获取用户的活跃订阅列表
     * @param userId 用户ID
     * @return 活跃订阅列表
     */
    List<Subscription> getActiveSubscriptionsByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID和订阅类型获取活跃订阅
     * @param userId 用户ID
     * @param subscriptionType 订阅类型
     * @return 活跃订阅
     */
    Subscription getActiveSubscriptionByUserAndType(@Param("userId") Long userId, @Param("subscriptionType") String subscriptionType);

    /**
     * 检查用户是否订阅了特定类型
     * @param userId 用户ID
     * @param subscriptionType 订阅类型
     * @return 是否订阅
     */
    boolean isUserSubscribed(@Param("userId") Long userId, @Param("subscriptionType") String subscriptionType);

    /**
     * 获取用户的所有订阅
     * @param userId 用户ID
     * @return 订阅列表
     */
    List<Subscription> getSubscriptionsByUserId(@Param("userId") Long userId);

    /**
     * 更新订阅状态
     * @param subscriptionId 订阅ID
     * @param status 状态
     * @return 影响行数
     */
    int updateSubscriptionStatus(@Param("subscriptionId") Long subscriptionId, @Param("status") String status);

    /**
     * 更新订阅信息
     * @param subscription 订阅信息
     * @return 影响行数
     */
    int updateSubscription(Subscription subscription);

    /**
     * 添加订阅
     * @param subscription 订阅信息
     * @return 影响行数
     */
    int addSubscription(Subscription subscription);

    /**
     * 根据用户ID和充电套餐ID获取活跃订阅列表
     * @param userId 用户ID
     * @param chargePlanId 充电套餐ID
     * @return 活跃订阅列表
     */
    List<Subscription> getActiveSubscriptionsByUserIdAndChargePlanId(@Param("userId") Long userId, @Param("chargePlanId") Long chargePlanId);

    /**
     * 根据用户ID和换电套餐ID获取活跃订阅列表
     * @param userId 用户ID
     * @param batteryPlanId 换电套餐ID
     * @return 活跃订阅列表
     */
    List<Subscription> getActiveSubscriptionsByUserIdAndBatteryPlanId(@Param("userId") Long userId, @Param("batteryPlanId") Long batteryPlanId);

    /**
     * 根据订阅ID获取订阅
     * @param subscriptionId 订阅ID
     * @return 订阅信息
     */
    Subscription getSubscriptionById(@Param("subscriptionId") Long subscriptionId);
}
