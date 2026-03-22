package com.chargelink.chargelink.service.impl;

import com.chargelink.chargelink.domain.ChargePlan;
import com.chargelink.chargelink.DTO.PageResult;
import com.chargelink.chargelink.mapper.ChargePlanMapper;
import com.chargelink.chargelink.service.ChargePlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ChargePlanServiceImpl implements ChargePlanService {

    private final ChargePlanMapper chargePlanMapper;

    @Autowired
    public ChargePlanServiceImpl(ChargePlanMapper chargePlanMapper) {
        this.chargePlanMapper = chargePlanMapper;
    }

    @Override
    public ChargePlan createDurationChargePlan(Long adminId, String planName, String description, Integer durationDays, BigDecimal price, String status) {
        validateRequest(adminId, planName, durationDays, price);
        
        // 如果状态为空，默认为ACTIVE
        if (status == null || status.trim().isEmpty()) {
            status = "ACTIVE";
        } else {
            status = status.trim().toUpperCase();
            if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
                throw new IllegalArgumentException("状态只能是ACTIVE或INACTIVE");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        ChargePlan chargePlan = new ChargePlan();
        chargePlan.setAdminId(adminId);
        chargePlan.setPlanName(planName.trim());
        chargePlan.setDescription(description);
        chargePlan.setDurationDays(durationDays);
        chargePlan.setPrice(price);
        chargePlan.setStatus(status);
        chargePlan.setCreatedTime(now);
        chargePlan.setUpdatedTime(now);

        int rows = chargePlanMapper.insertChargePlan(chargePlan);
        if (rows <= 0 || chargePlan.getPlanId() == null) {
            throw new RuntimeException("创建充电套餐失败");
        }
        log.info("创建充电套餐成功, planId: {}, planName: {}", chargePlan.getPlanId(), planName);
        return chargePlan;
    }

    @Override
    public ChargePlan getChargePlanById(Long planId) {
        if (planId == null || planId <= 0) {
            throw new IllegalArgumentException("套餐ID不能为空或小于等于0");
        }
        
        ChargePlan chargePlan = chargePlanMapper.getChargePlanById(planId);
        if (chargePlan == null) {
            throw new RuntimeException("充电套餐不存在，planId: " + planId);
        }
        return chargePlan;
    }

    @Override
    public PageResult<ChargePlan> getChargePlansByPage(String planName, String status, Integer pageNum, Integer pageSize) {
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
        List<ChargePlan> chargePlans = chargePlanMapper.getChargePlansByCondition(planName, status, offset, pageSize);
        
        // 查询总数
        Long total = chargePlanMapper.countChargePlansByCondition(planName, status);

        log.info("查询充电套餐列表, planName: {}, status: {}, pageNum: {}, pageSize: {}, total: {}", 
                planName, status, pageNum, pageSize, total);
        
        return new PageResult<>(chargePlans, total, pageNum, pageSize);
    }

    @Override
    public ChargePlan updateChargePlan(Long planId, String planName, String description, BigDecimal price, Integer durationDays, String status) {
        if (planId == null || planId <= 0) {
            throw new IllegalArgumentException("套餐ID不能为空或小于等于0");
        }

        // 检查套餐是否存在
        ChargePlan existingPlan = chargePlanMapper.getChargePlanById(planId);
        if (existingPlan == null) {
            throw new RuntimeException("充电套餐不存在，planId: " + planId);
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
            status = status.trim().toUpperCase();
            if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
                throw new IllegalArgumentException("状态只能是ACTIVE或INACTIVE");
            }
        } else {
            status = existingPlan.getStatus(); // 如果未提供状态，保持原状态
        }

        // 更新套餐信息
        ChargePlan chargePlan = new ChargePlan();
        chargePlan.setPlanId(planId);
        chargePlan.setPlanName(planName.trim());
        chargePlan.setDescription(description);
        chargePlan.setPrice(price);
        chargePlan.setDurationDays(durationDays);
        chargePlan.setStatus(status);

        int rows = chargePlanMapper.updateChargePlan(chargePlan);
        if (rows <= 0) {
            throw new RuntimeException("更新充电套餐失败");
        }

        log.info("更新充电套餐成功, planId: {}, planName: {}", planId, planName);
        
        // 返回更新后的套餐信息
        return chargePlanMapper.getChargePlanById(planId);
    }

    @Override
    public boolean deleteChargePlan(Long planId) {
        if (planId == null || planId <= 0) {
            throw new IllegalArgumentException("套餐ID不能为空或小于等于0");
        }

        // 检查套餐是否存在
        ChargePlan existingPlan = chargePlanMapper.getChargePlanById(planId);
        if (existingPlan == null) {
            throw new RuntimeException("充电套餐不存在，planId: " + planId);
        }

        int rows = chargePlanMapper.deleteChargePlan(planId);
        if (rows <= 0) {
            throw new RuntimeException("删除充电套餐失败");
        }

        log.info("删除充电套餐成功, planId: {}", planId);
        return true;
    }

    private void validateRequest(Long adminId, String planName, Integer durationDays, BigDecimal price) {
        if (adminId == null) {
            throw new IllegalArgumentException("管理员ID不能为空");
        }
        if (!StringUtils.hasText(planName)) {
            throw new IllegalArgumentException("套餐名称不能为空");
        }
        if (durationDays == null || durationDays <= 0) {
            throw new IllegalArgumentException("有效期天数必须为正整数");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("价格必须为非负数");
        }
    }
}

