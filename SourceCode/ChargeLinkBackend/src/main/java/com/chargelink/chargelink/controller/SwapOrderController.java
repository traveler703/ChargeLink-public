package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.SwapOrderService;
import com.chargelink.chargelink.domain.SwapOrder;
import com.chargelink.chargelink.DTO.PageResult;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Tag(name = "swap-order", description = "换电订单管理接口")
@RestController
@RequestMapping("/api")
public class SwapOrderController {
    
    @Autowired
    private SwapOrderService swapOrderService;

    @Operation(summary = "获取所有换电订单", description = "从数据库中获取所有换电订单数据（支持分页）")
    @GetMapping("/swap-orders")
    public CommonResult<PageResult<SwapOrder>> getAllSwapOrders(
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            PageResult<SwapOrder> pageResult = swapOrderService.getSwapOrdersByPage(currentPage, pageSize);
            return CommonResult.success(pageResult);
        } catch (Exception e) {
            log.error("获取换电订单列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取换电订单列表失败");
        }
    }

    @Operation(summary = "根据ID获取换电订单", description = "根据订单ID获取详细信息")
    @GetMapping("/swap-orders/{orderId}")
    public CommonResult<?> getSwapOrderById(@PathVariable Long orderId) {
        try {
            SwapOrder swapOrder = swapOrderService.getSwapOrderById(orderId);
            return CommonResult.success(swapOrder);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取换电订单信息失败, orderId: {}", orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取换电订单信息失败");
        }
    }

    @Operation(summary = "根据用户ID获取换电订单", description = "根据用户ID获取其所有换电订单")
    @GetMapping("/swap-orders/user/{userId}")
    public CommonResult<?> getSwapOrdersByUserId(@PathVariable Long userId) {
        try {
            List<SwapOrder> swapOrders = swapOrderService.getSwapOrdersByUserId(userId);
            return CommonResult.success(swapOrders);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户换电订单失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据电池ID获取换电订单", description = "根据电池ID获取相关换电订单")
    @GetMapping("/swap-orders/battery/{batteryId}")
    public CommonResult<?> getSwapOrdersByBatteryId(@PathVariable Long batteryId) {
        try {
            List<SwapOrder> swapOrders = swapOrderService.getSwapOrdersByBatteryId(batteryId);
            return CommonResult.success(swapOrders);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取电池相关订单失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据策略ID获取换电订单", description = "根据策略ID获取相关换电订单")
    @GetMapping("/swap-orders/policy/{policyId}")
    public CommonResult<?> getSwapOrdersByPolicyId(@PathVariable Long policyId) {
        try {
            List<SwapOrder> swapOrders = swapOrderService.getSwapOrdersByPolicyId(policyId);
            return CommonResult.success(swapOrders);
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

    @Operation(summary = "根据换电类型获取换电订单", description = "根据换电类型获取换电订单列表")
    @GetMapping("/swap-orders/type/{swapType}")
    public CommonResult<?> getSwapOrdersByType(@PathVariable String swapType) {
        try {
            List<SwapOrder> swapOrders = swapOrderService.getSwapOrdersByType(swapType);
            return CommonResult.success(swapOrders);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据换电类型获取换电订单失败, swapType: {}", swapType, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据状态获取换电订单", description = "根据状态获取换电订单列表（支持分页）")
    @GetMapping("/swap-orders/status/{orderStatus}")
    public CommonResult<PageResult<SwapOrder>> getSwapOrdersByStatus(
            @PathVariable String orderStatus,
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            PageResult<SwapOrder> pageResult = swapOrderService.getSwapOrdersByStatusByPage(currentPage, pageSize, orderStatus);
            return CommonResult.success(pageResult);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据状态获取换电订单失败, orderStatus: {}", orderStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取用户最近换电订单", description = "获取用户最近的换电订单")
    @GetMapping("/swap-orders/user/{userId}/recent")
    public CommonResult<?> getRecentSwapOrders(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<SwapOrder> swapOrders = swapOrderService.getRecentSwapOrders(userId, limit);
            return CommonResult.success(swapOrders);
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

    @Operation(summary = "根据电池健康度范围获取换电订单", description = "根据电池健康度范围获取换电订单")
    @GetMapping("/swap-orders/battery-health-range")
    public CommonResult<?> getSwapOrdersByBatteryHealthRange(
            @RequestParam BigDecimal minHealth,
            @RequestParam BigDecimal maxHealth) {
        try {
            List<SwapOrder> swapOrders = swapOrderService.getSwapOrdersByBatteryHealthRange(minHealth, maxHealth);
            return CommonResult.success(swapOrders);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据电池健康度范围获取换电订单失败, minHealth: {}, maxHealth: {}", minHealth, maxHealth, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取用户总消费金额", description = "获取指定用户的总消费金额")
    @GetMapping("/swap-orders/user/{userId}/total-amount")
    public CommonResult<?> getTotalAmountByUser(@PathVariable Long userId) {
        try {
            BigDecimal totalAmount = swapOrderService.getTotalAmountByUser(userId);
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

    @Operation(summary = "获取电池总收益", description = "获取指定电池的总收益")
    @GetMapping("/swap-orders/battery/{batteryId}/total-amount")
    public CommonResult<?> getTotalAmountByBattery(@PathVariable Long batteryId) {
        try {
            BigDecimal totalAmount = swapOrderService.getTotalAmountByBattery(batteryId);
            return CommonResult.success(totalAmount);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取电池总收益失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取用户换电次数", description = "获取指定用户的换电次数")
    @GetMapping("/swap-orders/user/{userId}/count")
    public CommonResult<?> getSwapCountByUser(@PathVariable Long userId) {
        try {
            int count = swapOrderService.getSwapCountByUser(userId);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户换电次数失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取电池使用次数", description = "获取指定电池的使用次数")
    @GetMapping("/swap-orders/battery/{batteryId}/count")
    public CommonResult<?> getSwapCountByBattery(@PathVariable Long batteryId) {
        try {
            int count = swapOrderService.getSwapCountByBattery(batteryId);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取电池使用次数失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取平均电池健康度", description = "获取换电时的平均电池健康度")
    @GetMapping("/swap-orders/average-battery-health")
    public CommonResult<?> getAverageBatteryHealthAtSwap() {
        try {
            BigDecimal averageHealth = swapOrderService.getAverageBatteryHealthAtSwap();
            return CommonResult.success(averageHealth);
        } catch (Exception e) {
            log.error("获取平均电池健康度失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计换电订单数量", description = "根据状态统计换电订单数量")
    @GetMapping("/swap-orders/count/{orderStatus}")
    public CommonResult<?> countSwapOrdersByStatus(@PathVariable String orderStatus) {
        try {
            int count = swapOrderService.countSwapOrdersByStatus(orderStatus);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计换电订单数量失败, orderStatus: {}", orderStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "检查用户近期是否有换电订单", description = "检查用户在指定分钟内是否有换电订单")
    @GetMapping("/swap-orders/check-recent")
    public CommonResult<?> hasRecentSwapOrder(
            @RequestParam Long userId,
            @RequestParam int minutes) {
        try {
            boolean hasRecent = swapOrderService.hasRecentSwapOrder(userId, minutes);
            return CommonResult.success(hasRecent);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("检查近期换电订单失败, userId: {}, minutes: {}", userId, minutes, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "计算换电价格", description = "根据换电类型和电池健康度计算价格")
    @GetMapping("/swap-orders/calculate-price")
    public CommonResult<?> calculateSwapPrice(
            @RequestParam String swapType,
            @RequestParam BigDecimal batteryHealth,
            @RequestParam(required = false) Long policyId) {
        try {
            BigDecimal price = swapOrderService.calculateSwapPrice(swapType, batteryHealth, policyId);
            return CommonResult.success(price);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("计算换电价格失败, swapType: {}, batteryHealth: {}", swapType, batteryHealth, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "创建换电订单", description = "创建一个新的换电订单")
    @PostMapping("/swap-orders/create")
    public CommonResult<?> createSwapOrder(
            @RequestParam Long userId,
            @RequestParam Long batteryId,
            @RequestParam(required = false) Long policyId,
            @RequestParam(required = false) String swapType) {
        try {
            String actualSwapType = swapType != null ? swapType : "normal";
            boolean success = swapOrderService.createSwapOrder(userId, batteryId, policyId, actualSwapType);
            if (success) {
                return CommonResult.success("换电订单创建成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电订单创建失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("创建换电订单失败, userId: {}, batteryId: {}", userId, batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "处理电池更换", description = "处理完整的电池更换流程")
    @PostMapping("/swap-orders/process-swap")
    public CommonResult<?> processBatterySwap(
            @RequestParam Long userId,
            @RequestParam(required = false) Long oldBatteryId,
            @RequestParam Long newBatteryId,
            @RequestParam(required = false) Long policyId,
            @RequestParam(required = false) String swapType) {
        try {
            String actualSwapType = swapType != null ? swapType : "normal";
            boolean success = swapOrderService.processBatterySwap(userId, oldBatteryId, newBatteryId, policyId, actualSwapType);
            if (success) {
                return CommonResult.success("电池更换处理成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池更换处理失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("处理电池更换失败, userId: {}, newBatteryId: {}", userId, newBatteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "添加换电订单", description = "添加新的换电订单")
    @PostMapping("/swap-orders")
    public CommonResult<?> addSwapOrder(@RequestBody SwapOrder swapOrder) {
        try {
            int result = swapOrderService.addSwapOrder(swapOrder);
            if (result > 0) {
                return CommonResult.success("换电订单添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电订单添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加换电订单失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "完成换电订单", description = "完成指定的换电订单")
    @PutMapping("/swap-orders/{orderId}/complete")
    public CommonResult<?> completeSwapOrder(
            @PathVariable Long orderId,
            @RequestParam BigDecimal batteryHealth,
            @RequestParam BigDecimal totalAmount) {
        try {
            boolean success = swapOrderService.completeSwapOrder(orderId, batteryHealth, totalAmount);
            if (success) {
                return CommonResult.success("换电订单完成成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电订单完成失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("完成换电订单失败, orderId: {}", orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "取消换电订单", description = "取消指定的换电订单")
    @PutMapping("/swap-orders/{orderId}/cancel")
    public CommonResult<?> cancelSwapOrder(@PathVariable Long orderId) {
        try {
            boolean success = swapOrderService.cancelSwapOrder(orderId);
            if (success) {
                return CommonResult.success("换电订单取消成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电订单取消失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("取消换电订单失败, orderId: {}", orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新换电订单", description = "根据订单ID更新换电订单信息")
    @PutMapping("/swap-orders/{orderId}")
    public CommonResult<?> updateSwapOrder(@PathVariable Long orderId, @RequestBody SwapOrder swapOrder) {
        try {
            swapOrder.setOrderId(orderId);
            int result = swapOrderService.updateSwapOrder(swapOrder);
            if (result > 0) {
                return CommonResult.success("换电订单更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电订单更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新换电订单失败, orderId: {}", orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新换电订单状态", description = "根据订单ID更新状态")
    @PutMapping("/swap-orders/{orderId}/status")
    public CommonResult<?> updateSwapOrderStatus(
            @PathVariable Long orderId, 
            @RequestParam String orderStatus) {
        try {
            int result = swapOrderService.updateSwapOrderStatus(orderId, orderStatus);
            if (result > 0) {
                return CommonResult.success("换电订单状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电订单状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新换电订单状态失败, orderId: {}, orderStatus: {}", orderId, orderStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除换电订单", description = "根据订单ID删除指定换电订单")
    @DeleteMapping("/swap-orders/{orderId}")
    public CommonResult<?> deleteSwapOrder(@PathVariable Long orderId) {
        try {
            int result = swapOrderService.deleteSwapOrder(orderId);
            if (result > 0) {
                return CommonResult.success("换电订单删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电订单删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除换电订单失败, orderId: {}", orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}