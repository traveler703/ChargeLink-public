package com.chargelink.chargelink.service.impl;

import com.chargelink.chargelink.domain.BatteryPlan;
import com.chargelink.chargelink.DTO.PageResult;
import com.chargelink.chargelink.mapper.BatteryPlanMapper;
import com.chargelink.chargelink.service.BatteryPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class BatteryPlanServiceImpl implements BatteryPlanService {

    private final BatteryPlanMapper batteryPlanMapper;

    @Autowired
    public BatteryPlanServiceImpl(BatteryPlanMapper batteryPlanMapper) {
        this.batteryPlanMapper = batteryPlanMapper;
    }

    @Override
    public BatteryPlan createDurationRentalPlan(Long adminId, String planName, Long batteryTypeId, String description, Integer durationDays, BigDecimal price, String status) {
        validateCreateRequest(adminId, planName, batteryTypeId, durationDays, price);
        
        // 如果状态为空，默认为active
        if (status == null || status.trim().isEmpty()) {
            status = "active";
        } else {
            status = status.trim().toLowerCase();
            if (!"active".equals(status) && !"inactive".equals(status)) {
                throw new IllegalArgumentException("状态只能是active或inactive");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        BatteryPlan plan = new BatteryPlan();
        plan.setAdminId(adminId);
        plan.setPlanName(planName.trim());
        plan.setBatteryTypeId(batteryTypeId);
        plan.setDescription(description);
        plan.setDurationDays(durationDays);
        plan.setPrice(price);
        plan.setStatus(status);
        plan.setPlanType("duration");
        plan.setMaxSwaps(null);
        plan.setCreatedTime(now);
        plan.setUpdatedTime(now);

        int rows = batteryPlanMapper.insertBatteryPlan(plan);
        if (rows <= 0 || plan.getPlanId() == null) {
            throw new RuntimeException("创建电池套餐失败");
        }
        log.info("创建换电套餐成功, planId: {}, planName: {}", plan.getPlanId(), planName);
        return plan;
    }

    @Override
    public BatteryPlan getBatteryPlanById(Long planId) {
        if (planId == null || planId <= 0) {
            throw new IllegalArgumentException("套餐ID不能为空或小于等于0");
        }
        
        BatteryPlan batteryPlan = batteryPlanMapper.getBatteryPlanById(planId);
        if (batteryPlan == null) {
            throw new RuntimeException("换电套餐不存在，planId: " + planId);
        }
        return batteryPlan;
    }

    @Override
    public PageResult<BatteryPlan> getBatteryPlansByPage(String planName, String status, Integer pageNum, Integer pageSize) {
        // 参数验证和默认值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100; // 限制最大每页数量
        }

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 查询数据
        List<BatteryPlan> batteryPlans = batteryPlanMapper.getBatteryPlansByCondition(planName, status, offset, pageSize);
        
        // 查询总数
        Long total = batteryPlanMapper.countBatteryPlansByCondition(planName, status);

        log.info("查询换电套餐列表, planName: {}, status: {}, pageNum: {}, pageSize: {}, total: {}", 
                planName, status, pageNum, pageSize, total);
        
        return new PageResult<>(batteryPlans, total, pageNum, pageSize);
    }

    @Override
    public BatteryPlan updateBatteryPlan(Long planId, String planName, Long batteryTypeId, String description, BigDecimal price, Integer durationDays, Integer maxSwaps, String status) {
        if (planId == null || planId <= 0) {
            throw new IllegalArgumentException("套餐ID不能为空或小于等于0");
        }

        // 检查套餐是否存在
        BatteryPlan existingPlan = batteryPlanMapper.getBatteryPlanById(planId);
        if (existingPlan == null) {
            throw new RuntimeException("换电套餐不存在，planId: " + planId);
        }

        // 验证必填字段
        if (!StringUtils.hasText(planName)) {
            throw new IllegalArgumentException("套餐名称不能为空");
        }
        if (durationDays == null || durationDays <= 0) {
            throw new IllegalArgumentException("有效期天数必须为正整数");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("价格必须为非负数");
        }

        // 验证状态
        if (status != null && !status.trim().isEmpty()) {
            status = status.trim().toLowerCase();
            if (!"active".equals(status) && !"inactive".equals(status)) {
                throw new IllegalArgumentException("状态只能是active或inactive");
            }
        } else {
            status = existingPlan.getStatus(); // 如果未提供状态，保持原状态
        }

        // 更新套餐信息
        BatteryPlan batteryPlan = new BatteryPlan();
        batteryPlan.setPlanId(planId);
        batteryPlan.setPlanName(planName.trim());
        batteryPlan.setBatteryTypeId(batteryTypeId);
        batteryPlan.setDescription(description);
        batteryPlan.setPrice(price);
        batteryPlan.setDurationDays(durationDays);
        batteryPlan.setMaxSwaps(maxSwaps);
        batteryPlan.setStatus(status);

        int rows = batteryPlanMapper.updateBatteryPlan(batteryPlan);
        if (rows <= 0) {
            throw new RuntimeException("更新换电套餐失败");
        }

        log.info("更新换电套餐成功, planId: {}, planName: {}", planId, planName);
        
        // 返回更新后的套餐信息
        return batteryPlanMapper.getBatteryPlanById(planId);
    }

    @Override
    public boolean deleteBatteryPlan(Long planId) {
        if (planId == null || planId <= 0) {
            throw new IllegalArgumentException("套餐ID不能为空或小于等于0");
        }

        // 检查套餐是否存在
        BatteryPlan existingPlan = batteryPlanMapper.getBatteryPlanById(planId);
        if (existingPlan == null) {
            throw new RuntimeException("换电套餐不存在，planId: " + planId);
        }

        int rows = batteryPlanMapper.deleteBatteryPlan(planId);
        if (rows <= 0) {
            throw new RuntimeException("删除换电套餐失败");
        }

        log.info("删除换电套餐成功, planId: {}", planId);
        return true;
    }

    private void validateCreateRequest(Long adminId, String planName, Long batteryTypeId, Integer durationDays, BigDecimal price) {
        if (adminId == null) {
            throw new IllegalArgumentException("管理员ID不能为空");
        }
        if (!StringUtils.hasText(planName)) {
            throw new IllegalArgumentException("套餐名称不能为空");
        }
        if (batteryTypeId != null && batteryTypeId <= 0) {
            throw new IllegalArgumentException("battery_type_id 必须为正数");
        }
        if (durationDays == null || durationDays <= 0) {
            throw new IllegalArgumentException("作用时长必须为正整数");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("价格必须为非负数");
        }
    }
}

