package com.chargelink.chargelink.controller;

import com.chargelink.chargelink.DTO.CreateBatteryPlanRequest;
import com.chargelink.chargelink.DTO.PurchaseBatteryPlanRequest;
import com.chargelink.chargelink.DTO.PurchaseBatteryPlanResponse;
import com.chargelink.chargelink.DTO.UpdateBatteryPlanRequest;
import com.chargelink.chargelink.DTO.PageResult;
import com.chargelink.chargelink.domain.BatteryPlan;
import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.BatteryPlanService;
import com.chargelink.chargelink.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "battery-plan", description = "电池套餐管理接口")
@RestController
@RequestMapping("/api")
public class BatteryPlanController {

    @Autowired
    private BatteryPlanService batteryPlanService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Operation(
        summary = "管理员设置按时长租用电池套餐", 
        description = "输入管理员ID、套餐名称、电池类型、描述、有效期、价格和状态，创建按时长租用的电池套餐。\n\n" +
                     "参数说明：\n" +
                     "- adminId: 管理员ID（必需）\n" +
                     "- planName: 套餐名称（必需）\n" +
                     "- batteryTypeId: 适用的电池类型ID（可选）\n" +
                     "- description: 套餐描述（可选）\n" +
                     "- durationDays: 有效期天数（必需）\n" +
                     "- price: 套餐价格（必需）\n" +
                     "- status: 套餐状态，active(启用) 或 inactive(禁用)，不传则默认为active（可选）"
    )
    @PostMapping("/battery-plans/duration")
    public CommonResult<?> createDurationRentalPlan(@RequestBody CreateBatteryPlanRequest request) {
        try {
            BatteryPlan batteryPlan = batteryPlanService.createDurationRentalPlan(
                request.getAdminId(),
                request.getPlanName(),
                request.getBatteryTypeId(),
                request.getDescription(),
                request.getDurationDays(),
                request.getPrice(),
                request.getStatus()
            );
            return CommonResult.success("换电套餐创建成功", batteryPlan);
        } catch (IllegalArgumentException e) {
            log.warn("创建电池套餐参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.error("创建电池套餐失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        } catch (Exception e) {
            log.error("创建电池套餐出现系统异常", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "创建电池套餐失败");
        }
    }

    @Operation(
        summary = "获取换电套餐详情", 
        description = "根据套餐ID获取换电套餐的详细信息"
    )
    @GetMapping("/battery-plans/{planId}")
    public CommonResult<?> getBatteryPlanById(@PathVariable Long planId) {
        try {
            BatteryPlan batteryPlan = batteryPlanService.getBatteryPlanById(planId);
            return CommonResult.success(batteryPlan);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取换电套餐详情失败, planId: {}", planId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取换电套餐详情失败");
        }
    }

    @Operation(
        summary = "分页查询换电套餐列表", 
        description = "支持按套餐名称搜索和状态筛选的分页查询。\n\n" +
                     "参数说明：\n" +
                     "- planName: 套餐名称（关键词搜索，可选）\n" +
                     "- status: 状态筛选，active(启用) 或 inactive(禁用)，不传表示全部（可选）\n" +
                     "- pageNum: 页码，从1开始（可选，默认1）\n" +
                     "- pageSize: 每页大小（可选，默认10）"
    )
    @GetMapping("/battery-plans")
    public CommonResult<?> getBatteryPlansByPage(
            @RequestParam(required = false) String planName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            PageResult<BatteryPlan> pageResult = batteryPlanService.getBatteryPlansByPage(planName, status, pageNum, pageSize);
            return CommonResult.success(pageResult);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("查询换电套餐列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "查询换电套餐列表失败");
        }
    }

    @Operation(
        summary = "更新换电套餐", 
        description = "更新换电套餐的信息，包括名称、电池类型、描述、价格、时长、最大换电次数和状态。\n\n" +
                     "参数说明：\n" +
                     "- planId: 套餐ID（路径参数，必需）\n" +
                     "- planName: 套餐名称（必需）\n" +
                     "- batteryTypeId: 适用的电池类型ID（可选）\n" +
                     "- description: 套餐描述（可选）\n" +
                     "- price: 套餐价格（必需）\n" +
                     "- durationDays: 有效期天数（必需）\n" +
                     "- maxSwaps: 最大换电次数（可选）\n" +
                     "- status: 套餐状态，active(启用) 或 inactive(禁用)（可选，不传则保持原状态）"
    )
    @PutMapping("/battery-plans/{planId}")
    public CommonResult<?> updateBatteryPlan(
            @PathVariable Long planId,
            @RequestBody UpdateBatteryPlanRequest request) {
        try {
            BatteryPlan batteryPlan = batteryPlanService.updateBatteryPlan(
                    planId,
                    request.getPlanName(),
                    request.getBatteryTypeId(),
                    request.getDescription(),
                    request.getPrice(),
                    request.getDurationDays(),
                    request.getMaxSwaps(),
                    request.getStatus()
            );
            return CommonResult.success("换电套餐更新成功", batteryPlan);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新换电套餐失败, planId: {}", planId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "更新换电套餐失败");
        }
    }

    @Operation(
        summary = "删除换电套餐", 
        description = "根据套餐ID删除换电套餐"
    )
    @DeleteMapping("/battery-plans/{planId}")
    public CommonResult<?> deleteBatteryPlan(@PathVariable Long planId) {
        try {
            boolean success = batteryPlanService.deleteBatteryPlan(planId);
            if (success) {
                return CommonResult.success("换电套餐删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "删除换电套餐失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除换电套餐失败, planId: {}", planId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "删除换电套餐失败");
        }
    }

    @Operation(summary = "用户购买换电套餐", description = "输入用户ID与套餐ID，购买换电套餐（默认支付成功）")
    @PostMapping("/subscriptions/battery-plans/purchase")
    public CommonResult<?> purchaseBatteryPlan(@RequestBody PurchaseBatteryPlanRequest request) {
        try {
            PurchaseBatteryPlanResponse response = subscriptionService.purchaseSwapPlan(request.getUserId(), request.getBatteryPlanId());
            return CommonResult.success(response);
        } catch (IllegalArgumentException e) {
            log.warn("购买换电套餐参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("购买换电套餐业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("购买换电套餐失败, request: {}", request, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "购买换电套餐失败");
        }
    }

}