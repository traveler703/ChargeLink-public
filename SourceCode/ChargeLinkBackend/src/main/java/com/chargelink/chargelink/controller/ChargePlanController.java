package com.chargelink.chargelink.controller;

import com.chargelink.chargelink.DTO.CreateChargePlanRequest;
import com.chargelink.chargelink.DTO.PurchaseChargePlanRequest;
import com.chargelink.chargelink.DTO.PurchaseChargePlanResponse;
import com.chargelink.chargelink.DTO.UpdateChargePlanRequest;
import com.chargelink.chargelink.DTO.PageResult;
import com.chargelink.chargelink.domain.ChargePlan;
import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.ChargePlanService;
import com.chargelink.chargelink.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "charge-plan", description = "充电套餐管理接口")
@RestController
@RequestMapping("/api")
public class ChargePlanController {

    @Autowired
    private ChargePlanService chargePlanService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Operation(
        summary = "管理员设置按时长的充电套餐", 
        description = "输入管理员ID、套餐名称、描述、有效期、价格和状态，创建充电套餐。\n\n" +
                     "参数说明：\n" +
                     "- adminId: 管理员ID（必需）\n" +
                     "- planName: 套餐名称（必需）\n" +
                     "- description: 套餐描述（可选）\n" +
                     "- durationDays: 有效期天数（必需）\n" +
                     "- price: 套餐价格（必需）\n" +
                     "- status: 套餐状态，ACTIVE(启用) 或 INACTIVE(禁用)，不传则默认为ACTIVE（可选）"
    )
    @PostMapping("/charge-plans/duration")
    public CommonResult<?> createDurationChargePlan(@RequestBody CreateChargePlanRequest request) {
        try {
            ChargePlan chargePlan = chargePlanService.createDurationChargePlan(
                    request.getAdminId(),
                    request.getPlanName(),
                    request.getDescription(),
                    request.getDurationDays(),
                    request.getPrice(),
                    request.getStatus()
            );
            return CommonResult.success("充电套餐创建成功", chargePlan);
        } catch (IllegalArgumentException e) {
            log.warn("创建充电套餐参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.error("创建充电套餐失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        } catch (Exception e) {
            log.error("创建充电套餐出现系统异常", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "创建充电套餐失败");
        }
    }

    @Operation(
        summary = "获取充电套餐详情", 
        description = "根据套餐ID获取充电套餐的详细信息"
    )
    @GetMapping("/charge-plans/{planId}")
    public CommonResult<?> getChargePlanById(@PathVariable Long planId) {
        try {
            ChargePlan chargePlan = chargePlanService.getChargePlanById(planId);
            return CommonResult.success(chargePlan);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取充电套餐详情失败, planId: {}", planId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取充电套餐详情失败");
        }
    }

    @Operation(
        summary = "分页查询充电套餐列表", 
        description = "支持按套餐名称搜索和状态筛选的分页查询。\n\n" +
                     "参数说明：\n" +
                     "- planName: 套餐名称（关键词搜索，可选）\n" +
                     "- status: 状态筛选，ACTIVE(启用) 或 INACTIVE(禁用)，不传表示全部（可选）\n" +
                     "- pageNum: 页码，从1开始（可选，默认1）\n" +
                     "- pageSize: 每页大小（可选，默认10）"
    )
    @GetMapping("/charge-plans")
    public CommonResult<?> getChargePlansByPage(
            @RequestParam(required = false) String planName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            PageResult<ChargePlan> pageResult = chargePlanService.getChargePlansByPage(planName, status, pageNum, pageSize);
            return CommonResult.success(pageResult);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("查询充电套餐列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "查询充电套餐列表失败");
        }
    }

    @Operation(
        summary = "更新充电套餐", 
        description = "更新充电套餐的信息，包括名称、描述、价格、时长和状态。\n\n" +
                     "参数说明：\n" +
                     "- planId: 套餐ID（路径参数，必需）\n" +
                     "- planName: 套餐名称（必需）\n" +
                     "- description: 套餐描述（可选）\n" +
                     "- price: 套餐价格（必需）\n" +
                     "- durationDays: 有效期天数（必需）\n" +
                     "- status: 套餐状态，ACTIVE(启用) 或 INACTIVE(禁用)（可选，不传则保持原状态）"
    )
    @PutMapping("/charge-plans/{planId}")
    public CommonResult<?> updateChargePlan(
            @PathVariable Long planId,
            @RequestBody UpdateChargePlanRequest request) {
        try {
            ChargePlan chargePlan = chargePlanService.updateChargePlan(
                    planId,
                    request.getPlanName(),
                    request.getDescription(),
                    request.getPrice(),
                    request.getDurationDays(),
                    request.getStatus()
            );
            return CommonResult.success("充电套餐更新成功", chargePlan);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新充电套餐失败, planId: {}", planId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "更新充电套餐失败");
        }
    }

    @Operation(
        summary = "删除充电套餐", 
        description = "根据套餐ID删除充电套餐"
    )
    @DeleteMapping("/charge-plans/{planId}")
    public CommonResult<?> deleteChargePlan(@PathVariable Long planId) {
        try {
            boolean success = chargePlanService.deleteChargePlan(planId);
            if (success) {
                return CommonResult.success("充电套餐删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "删除充电套餐失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除充电套餐失败, planId: {}", planId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "删除充电套餐失败");
        }
    }

    @Operation(summary = "用户购买充电套餐", description = "输入用户ID与套餐ID，购买充电套餐（默认支付成功）")
    @PostMapping("/subscriptions/charge-plans/purchase")
    public CommonResult<?> purchaseChargePlan(@RequestBody PurchaseChargePlanRequest request) {
        try {
            PurchaseChargePlanResponse response = subscriptionService.purchaseChargePlan(
                    request.getUserId(), request.getChargePlanId());
            return CommonResult.success(response);
        } catch (IllegalArgumentException e) {
            log.warn("购买充电套餐参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("购买充电套餐业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("购买充电套餐失败, request: {}", request, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "购买充电套餐失败");
        }
    }

}

