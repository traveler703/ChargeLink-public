package com.chargelink.chargelink.service;

import com.chargelink.chargelink.domain.BatteryPlan;
import com.chargelink.chargelink.DTO.PageResult;
import java.math.BigDecimal;

public interface BatteryPlanService {

    BatteryPlan createDurationRentalPlan(Long adminId, String planName, Long batteryTypeId, String description, Integer durationDays, BigDecimal price, String status);

    BatteryPlan getBatteryPlanById(Long planId);

    PageResult<BatteryPlan> getBatteryPlansByPage(String planName, String status, Integer pageNum, Integer pageSize);

    BatteryPlan updateBatteryPlan(Long planId, String planName, Long batteryTypeId, String description, BigDecimal price, Integer durationDays, Integer maxSwaps, String status);

    boolean deleteBatteryPlan(Long planId);
}

