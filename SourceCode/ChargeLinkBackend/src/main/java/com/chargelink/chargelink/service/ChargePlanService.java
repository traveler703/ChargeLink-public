package com.chargelink.chargelink.service;

import com.chargelink.chargelink.domain.ChargePlan;
import com.chargelink.chargelink.DTO.PageResult;

import java.math.BigDecimal;
import java.util.List;

public interface ChargePlanService {

    ChargePlan createDurationChargePlan(Long adminId, String planName, String description, Integer durationDays, BigDecimal price, String status);

    ChargePlan getChargePlanById(Long planId);

    PageResult<ChargePlan> getChargePlansByPage(String planName, String status, Integer pageNum, Integer pageSize);

    ChargePlan updateChargePlan(Long planId, String planName, String description, BigDecimal price, Integer durationDays, String status);

    boolean deleteChargePlan(Long planId);
}

