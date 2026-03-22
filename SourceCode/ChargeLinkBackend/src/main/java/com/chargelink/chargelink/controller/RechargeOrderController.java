package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.RechargeOrderService;
import com.chargelink.chargelink.domain.RechargeOrder;
import com.chargelink.chargelink.DTO.PageResult;
import com.chargelink.chargelink.DTO.OrderStatusDTO;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Tag(name = "recharge-order", description = "充电订单管理接口")
@RestController
@RequestMapping("/api")
public class RechargeOrderController {
    
    @Autowired
    private RechargeOrderService rechargeOrderService;

    @Operation(summary = "获取所有充电订单", description = "从数据库中获取所有充电订单数据（支持分页）")
    @GetMapping("/recharge-orders")
    public CommonResult<PageResult<RechargeOrder>> getAllRechargeOrders(
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            PageResult<RechargeOrder> pageResult = rechargeOrderService.getRechargeOrdersByPage(currentPage, pageSize);
            return CommonResult.success(pageResult);
        } catch (Exception e) {
            log.error("获取充电订单列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取充电订单列表失败");
        }
    }

    @Operation(summary = "根据ID获取充电订单", description = "根据订单ID获取详细信息")
    @GetMapping("/recharge-orders/{orderId}")
    public CommonResult<?> getRechargeOrderById(@PathVariable Long orderId) {
        try {
            RechargeOrder rechargeOrder = rechargeOrderService.getRechargeOrderById(orderId);
            return CommonResult.success(rechargeOrder);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取充电订单信息失败, orderId: {}", orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取充电订单信息失败");
        }
    }

    @Operation(summary = "根据用户ID获取充电订单", description = "根据用户ID获取其所有充电订单")
    @GetMapping("/recharge-orders/user/{userId}")
    public CommonResult<?> getRechargeOrdersByUserId(@PathVariable Long userId) {
        try {
            List<RechargeOrder> rechargeOrders = rechargeOrderService.getRechargeOrdersByUserId(userId);
            return CommonResult.success(rechargeOrders);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户充电订单失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据充电桩ID获取充电订单", description = "根据充电桩ID获取相关充电订单")
    @GetMapping("/recharge-orders/pile/{pileId}")
    public CommonResult<?> getRechargeOrdersByPileId(@PathVariable Long pileId) {
        try {
            List<RechargeOrder> rechargeOrders = rechargeOrderService.getRechargeOrdersByPileId(pileId);
            return CommonResult.success(rechargeOrders);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取充电桩订单失败, pileId: {}", pileId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据策略ID获取充电订单", description = "根据策略ID获取相关充电订单")
    @GetMapping("/recharge-orders/policy/{policyId}")
    public CommonResult<?> getRechargeOrdersByPolicyId(@PathVariable Long policyId) {
        try {
            List<RechargeOrder> rechargeOrders = rechargeOrderService.getRechargeOrdersByPolicyId(policyId);
            return CommonResult.success(rechargeOrders);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取策略相关订单失败, policyId: {}", policyId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据状态获取充电订单", description = "根据状态获取充电订单列表（支持分页）")
    @GetMapping("/recharge-orders/status/{orderStatus}")
    public CommonResult<PageResult<RechargeOrder>> getRechargeOrdersByStatus(
            @PathVariable String orderStatus,
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            PageResult<RechargeOrder> pageResult = rechargeOrderService.getRechargeOrdersByStatusByPage(currentPage, pageSize, orderStatus);
            return CommonResult.success(pageResult);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据状态获取充电订单失败, orderStatus: {}", orderStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取所有活跃充电订单", description = "获取所有进行中的充电订单")
    @GetMapping("/recharge-orders/active")
    public CommonResult<?> getActiveRechargeOrders() {
        try {
            List<RechargeOrder> rechargeOrders = rechargeOrderService.getActiveRechargeOrders();
            return CommonResult.success(rechargeOrders);
        } catch (Exception e) {
            log.error("获取活跃充电订单失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取用户已完成的充电订单", description = "获取指定用户已完成的充电订单")
    @GetMapping("/recharge-orders/user/{userId}/completed")
    public CommonResult<?> getCompletedRechargeOrdersByUser(@PathVariable Long userId) {
        try {
            List<RechargeOrder> rechargeOrders = rechargeOrderService.getCompletedRechargeOrdersByUser(userId);
            return CommonResult.success(rechargeOrders);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户已完成订单失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取用户最近充电订单", description = "获取用户最近的充电订单")
    @GetMapping("/recharge-orders/user/{userId}/recent")
    public CommonResult<?> getRecentRechargeOrders(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<RechargeOrder> rechargeOrders = rechargeOrderService.getRecentRechargeOrders(userId, limit);
            return CommonResult.success(rechargeOrders);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户最近订单失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取用户总用电量", description = "获取指定用户的总用电量")
    @GetMapping("/recharge-orders/user/{userId}/total-power")
    public CommonResult<?> getTotalPowerUsedByUser(@PathVariable Long userId) {
        try {
            BigDecimal totalPower = rechargeOrderService.getTotalPowerUsedByUser(userId);
            return CommonResult.success(totalPower);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户总用电量失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取用户总消费金额", description = "获取指定用户的总消费金额")
    @GetMapping("/recharge-orders/user/{userId}/total-amount")
    public CommonResult<?> getTotalAmountByUser(@PathVariable Long userId) {
        try {
            BigDecimal totalAmount = rechargeOrderService.getTotalAmountByUser(userId);
            return CommonResult.success(totalAmount);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户总消费金额失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取充电桩总用电量", description = "获取指定充电桩的总用电量")
    @GetMapping("/recharge-orders/pile/{pileId}/total-power")
    public CommonResult<?> getTotalPowerUsedByPile(@PathVariable Long pileId) {
        try {
            BigDecimal totalPower = rechargeOrderService.getTotalPowerUsedByPile(pileId);
            return CommonResult.success(totalPower);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取充电桩总用电量失败, pileId: {}", pileId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取充电桩总收益", description = "获取指定充电桩的总收益")
    @GetMapping("/recharge-orders/pile/{pileId}/total-amount")
    public CommonResult<?> getTotalAmountByPile(@PathVariable Long pileId) {
        try {
            BigDecimal totalAmount = rechargeOrderService.getTotalAmountByPile(pileId);
            return CommonResult.success(totalAmount);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取充电桩总收益失败, pileId: {}", pileId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取用户充电次数", description = "获取指定用户的充电次数")
    @GetMapping("/recharge-orders/user/{userId}/count")
    public CommonResult<?> getRechargeCountByUser(@PathVariable Long userId) {
        try {
            int count = rechargeOrderService.getRechargeCountByUser(userId);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户充电次数失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取充电桩使用次数", description = "获取指定充电桩的使用次数")
    @GetMapping("/recharge-orders/pile/{pileId}/count")
    public CommonResult<?> getRechargeCountByPile(@PathVariable Long pileId) {
        try {
            int count = rechargeOrderService.getRechargeCountByPile(pileId);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取充电桩使用次数失败, pileId: {}", pileId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计充电订单数量", description = "根据状态统计充电订单数量")
    @GetMapping("/recharge-orders/count/{orderStatus}")
    public CommonResult<?> countRechargeOrdersByStatus(@PathVariable String orderStatus) {
        try {
            int count = rechargeOrderService.countRechargeOrdersByStatus(orderStatus);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计充电订单数量失败, orderStatus: {}", orderStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "检查用户订单状态", description = "检查用户的订单状态。优先返回charging状态和订单ID，如果没有则返回pending_payment状态和订单ID，如果都没有则返回completed状态")
    @GetMapping("/recharge-orders/check-active")
    public CommonResult<OrderStatusDTO> checkOrderStatus(
            @RequestParam Long userId) {
        try {
            OrderStatusDTO orderStatus = rechargeOrderService.checkOrderStatus(userId);
            return CommonResult.success(orderStatus);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("检查订单状态失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }



    @Operation(
        summary = "开始充电订单", 
        description = "开始一个新的充电订单，并创建支付记录。\n\n" +
                     "前置检查：\n" +
                     "1. 检查rechargeorder表中该用户是否存在pending_payment或charging状态的订单，如果存在则不允许开始新订单\n\n" +
                     "计费策略与套餐选择：\n" +
                     "1. 根据pileId找到所属充电站，优先匹配同省/市/区的计费策略；\n" +
                     "2. 若无精确匹配，则使用该城市的默认计费策略；若仍无则回退到通用标准策略；\n" +
                     "3. 同时校验用户是否拥有可用的充电套餐订阅，选定charge_plan_id以绑定到订单。\n\n" +
                     "支付记录：\n" +
                     "创建充电订单后立即创建支付记录：type=\"recharge\"，related_id为充电订单ID，amount=0，created_time为当前时间。"
    )
    @PostMapping("/recharge-orders/start")
    public CommonResult<?> startRechargeOrder(
            @RequestParam Long userId,
            @RequestParam Long pileId) {
        try {
            boolean success = rechargeOrderService.startRechargeOrder(userId, pileId);
            if (success) {
                return CommonResult.success("充电订单开始成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "充电订单开始失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("开始充电订单失败, userId: {}, pileId: {}", userId, pileId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }


    @Operation(
        summary = "结束充电订单", 
        description = "自动计算电量并根据是否绑定充电套餐决定计费，并更新支付记录金额。\n\n" +
                "计费逻辑：\n" +
                "- 若订单未绑定套餐，按计费策略计算金额并置为待支付\n" +
                "- 若绑定套餐，则金额记为0，订单直接完成\n\n" +
                "支付记录：\n" +
                "更新开始充电时创建的支付记录：查找对应的支付记录，更新amount为计算出的金额（有套餐则为0，无套餐则为计算金额）。\n\n" +
                "积分奖励：\n" +
                "结束充电订单时，用户积分增加3点（current_points加3）。"
    )
    @PutMapping("/recharge-orders/{orderId}/end")
    public CommonResult<?> endRechargeOrder(@PathVariable Long orderId) {
        try {
            boolean success = rechargeOrderService.endRechargeOrder(orderId);
            if (success) {
                return CommonResult.success("充电订单结束成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "充电订单结束失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("结束充电订单失败, orderId: {}", orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "支付充电订单", description = "支付充电订单。返回支付宝H5支付URL，用户打开URL完成支付。")
    @PostMapping("/recharge-orders/pay")
    public CommonResult<?> payRechargeOrder(
            @RequestParam Long userId,
            @RequestParam Long orderId) {
        try {
            com.chargelink.chargelink.DTO.RechargePaymentResponse response = rechargeOrderService.payRechargeOrder(userId, orderId);
            return CommonResult.success(response);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("支付充电订单失败, userId: {}, orderId: {}", userId, orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }




}