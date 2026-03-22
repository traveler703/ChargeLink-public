package com.chargelink.chargelink.controller;

import com.chargelink.chargelink.domain.BatteryPlan;
import com.chargelink.chargelink.domain.ChargePlan;
import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.BatteryPlanService;
import com.chargelink.chargelink.service.ChargePlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "plan", description = "套餐推荐接口")
@RestController
@RequestMapping("/api")
public class PlanController {

    @Autowired
    private ChargePlanService chargePlanService;

    @Autowired
    private BatteryPlanService batteryPlanService;

    @Operation(
        summary = "获取推荐套餐列表（移动端）", 
        description = "获取推荐套餐列表，用于移动端推荐界面。\n\n" +
                     "使用场景：\n" +
                     "1. 获取启用的全部套餐：`GET /api/plans/recommended?status=active`\n" +
                     "2. 获取启用的换电套餐：`GET /api/plans/recommended?planType=battery&status=active`\n" +
                     "3. 获取启用的充电套餐：`GET /api/plans/recommended?planType=charge&status=active`\n\n" +
                     "参数说明：\n" +
                     "- planType: 套餐类型筛选，可选值：charge(充电套餐)、battery(换电套餐)，不传表示全部（可选）\n" +
                     "- status: 状态筛选，传 `active` 表示只返回启用的套餐（可选）\n\n" +
                     "返回说明：\n" +
                     "- chargePlans: 充电套餐列表\n" +
                     "- batteryPlans: 换电套餐列表"
    )
    @GetMapping("/plans/recommended")
    public CommonResult<?> getRecommendedPlans(
            @RequestParam(required = false) String planType,
            @RequestParam(required = false) String status) {
        try {
            Map<String, List<?>> result = new HashMap<>();
            
            // 根据planType决定返回哪些套餐
            if (planType == null || planType.isEmpty() || "charge".equalsIgnoreCase(planType)) {
                // 查询充电套餐
                String chargeStatus = null;
                if (status != null && status.equalsIgnoreCase("active")) {
                    chargeStatus = "ACTIVE";
                } else if (status != null && status.equalsIgnoreCase("inactive")) {
                    chargeStatus = "INACTIVE";
                }
                List<ChargePlan> chargePlans = chargePlanService.getChargePlansByPage(null, chargeStatus, 1, 100).getList();
                result.put("chargePlans", chargePlans);
            } else {
                // 如果指定了只查询换电套餐，则不返回充电套餐
                result.put("chargePlans", new ArrayList<>());
            }
            
            if (planType == null || planType.isEmpty() || "battery".equalsIgnoreCase(planType)) {
                // 查询换电套餐
                String batteryStatus = null;
                if (status != null && status.equalsIgnoreCase("active")) {
                    batteryStatus = "active";
                } else if (status != null && status.equalsIgnoreCase("inactive")) {
                    batteryStatus = "inactive";
                } else if (status != null) {
                    batteryStatus = status.toLowerCase();
                }
                List<BatteryPlan> batteryPlans = batteryPlanService.getBatteryPlansByPage(null, batteryStatus, 1, 100).getList();
                result.put("batteryPlans", batteryPlans);
            } else {
                // 如果指定了只查询充电套餐，则不返回换电套餐
                result.put("batteryPlans", new ArrayList<>());
            }
            
            return CommonResult.success(result);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取推荐套餐列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取推荐套餐列表失败");
        }
    }
}

