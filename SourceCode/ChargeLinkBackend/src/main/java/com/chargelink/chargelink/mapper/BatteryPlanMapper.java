package com.chargelink.chargelink.mapper;

import com.chargelink.chargelink.domain.BatteryPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BatteryPlanMapper {

    int insertBatteryPlan(BatteryPlan batteryPlan);

    BatteryPlan getBatteryPlanById(Long planId);

    List<BatteryPlan> getBatteryPlansByCondition(
            @Param("planName") String planName,
            @Param("status") String status,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize);

    Long countBatteryPlansByCondition(
            @Param("planName") String planName,
            @Param("status") String status);

    int updateBatteryPlan(BatteryPlan batteryPlan);

    int deleteBatteryPlan(Long planId);
}

