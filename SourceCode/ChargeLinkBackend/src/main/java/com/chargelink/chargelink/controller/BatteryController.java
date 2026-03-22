package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.BatteryService;
import com.chargelink.chargelink.domain.Battery;
import com.chargelink.chargelink.DTO.AddBatteryRequest;
import com.chargelink.chargelink.DTO.BatteryStockoutRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "battery", description = "电池管理接口")
@RestController
@RequestMapping("/api")
public class BatteryController {

    @Autowired
    private BatteryService batteryService;

    @Operation(summary = "获取所有电池", description = "从数据库中获取所有电池数据")
    @GetMapping("/batteries")
    public CommonResult<?> getAllBatteries() {
        try {
            return CommonResult.success(batteryService.getAllBatteries());
        } catch (Exception e) {
            log.error("获取电池列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据ID获取电池", description = "根据电池ID获取详细信息")
    @GetMapping("/batteries/{batteryId}")
    public CommonResult<?> getBatteryById(@PathVariable Long batteryId) {
        try {
            return CommonResult.success(batteryService.getBatteryById(batteryId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取电池信息失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取电池信息失败");
        }
    }

    @Operation(summary = "根据状态获取电池", description = "根据状态获取电池列表")
    @GetMapping("/batteries/status/{status}")
    public CommonResult<?> getBatteriesByStatus(@PathVariable String status) {
        try {
            return CommonResult.success(batteryService.getBatteriesByStatus(status));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据状态获取电池失败, status: {}", status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据类型获取电池", description = "根据电池类型获取电池列表")
    @GetMapping("/batteries/type/{batteryType}")
    public CommonResult<?> getBatteriesByType(@PathVariable String batteryType) {
        try {
            return CommonResult.success(batteryService.getBatteriesByType(batteryType));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据类型获取电池失败, batteryType: {}", batteryType, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取需要维护的电池", description = "获取健康度低于阈值的需要维护的电池列表")
    @GetMapping("/batteries/need-maintenance")
    public CommonResult<?> getBatteriesNeedMaintenance(
            @RequestParam(required = false) BigDecimal healthThreshold) {
        try {
            return CommonResult.success(batteryService.getBatteriesNeedMaintenance(healthThreshold));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取需要维护的电池列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计电池数量", description = "根据状态统计电池数量")
    @GetMapping("/batteries/count/{status}")
    public CommonResult<?> countBatteriesByStatus(@PathVariable String status) {
        try {
            int count = batteryService.countBatteriesByStatus(status);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计电池数量失败, status: {}", status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(
        summary = "添加新电池", 
        description = "向数据库中添加一个新电池并完成入库，同步创建电池部署记录。\n\n" +
                     "必需字段：\n" +
                     "- managerId: 管理员ID\n" +
                     "- batteryTypeId: 电池类型ID\n" +
                     "- batteryType: 电池类型名称（例如：\"锂电池48V20Ah\"）\n" +
                     "- manufactureDate: 生产日期（格式：\"2024-01-01\"）\n" +
                     "- purchaseDate: 采购日期（格式：\"2024-01-15\"）\n" +
                     "- initialCapacity: 初始容量（单位：Ah，例如：20）\n" +
                     "- currentHealthPercentage: 当前健康度百分比（0-100，例如：95.5）\n\n" +
                     "默认值：\n" +
                     "- totalCycles: 0（总循环次数）\n" +
                     "- status: \"in_stock\"（电池状态：库存中）\n\n" +
                     "入库记录：\n" +
                     "添加成功后会自动创建电池部署记录（入库记录）：\n" +
                     "- event_type: \"stockin\"\n" +
                     "- from_status: \"not_in_stock\"\n" +
                     "- to_status: \"in_stock\"\n" +
                     "- operator_type: \"manager\"\n" +
                     "- operator_id: 输入的管理员ID"
    )
    @PostMapping("/batteries")
    public CommonResult<?> addBattery(@RequestBody AddBatteryRequest request) {
        try {
            // 构建Battery对象
            Battery battery = new Battery();
            battery.setBatteryTypeId(request.getBatteryTypeId());
            battery.setBatteryType(request.getBatteryType());
            battery.setManufactureDate(request.getManufactureDate());
            battery.setPurchaseDate(request.getPurchaseDate());
            battery.setInitialCapacity(request.getInitialCapacity());
            battery.setCurrentHealthPercentage(request.getCurrentHealthPercentage());
            
            int result = batteryService.addBatteryWithManager(battery, request.getManagerId());
            if (result > 0) {
                return CommonResult.success("电池添加成功并完成入库");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加电池失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(
        summary = "电池出库入柜", 
        description = "工作人员将在库的电池出库并放入换电柜槽位。\n\n" +
                     "必需字段：\n" +
                     "- operationStaffId: 操作人员ID（Operation Staff ID）\n" +
                     "- batteryId: 电池ID\n" +
                     "- slotId: 槽位ID（Slot ID）\n\n" +
                     "流程：\n" +
                     "1. 修改电池状态为 in_cabinet\n" +
                     "2. 创建电池部署记录（event_type: withdraw, from: in_stock, to: in_cabinet, operator_type: operator）\n" +
                     "3. 创建电池存储记录（slot_id, battery_id, stored_time）\n" +
                     "4. 更新槽位状态为 occupied（从空闲状态变为有电池状态）\n\n" +
                     "前置条件：\n" +
                     "- 电池状态必须为 in_stock\n" +
                     "- 槽位必须未被占用\n" +
                     "- 电池不能在另一个槽位中"
    )
    @PostMapping("/batteries/stockout-to-cabinet")
    public CommonResult<?> stockoutBatteryToCabinet(@RequestBody BatteryStockoutRequest request) {
        try {
            boolean success = batteryService.stockoutBatteryToCabinet(
                request.getBatteryId(), 
                request.getSlotId(), 
                request.getOperationStaffId()
            );
            if (success) {
                return CommonResult.success("电池出库入柜成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池出库入柜失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("电池出库入柜失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(
        summary = "用户从槽位取出电池", 
        description = "用户从换电柜槽位中取出电池，并创建换电订单和支付记录。\n\n" +
                     "必需字段：\n" +
                     "- userId: 用户ID\n" +
                     "- slotId: 槽位ID\n\n" +
                     "流程：\n" +
                     "1. 检查槽位状态：如果status为occupied则有电池，如果为available则没有电池\n" +
                     "2. 获取槽位中的电池ID\n" +
                    "3. 检查swaporder表：该用户不能存在pending_payment或charging状态的订单\n" +
                    "4. 确定battery_plan_id（换电套餐）：\n" +
                    "   - 仅从subscription表中查找该user_id且subscription_type为swap、status为active的订阅记录\n" +
                    "   - 如果没有任何active的swap订阅，则无法取出电池\n" +
                    "   - 如果存在多条：优先选择remaining_times不为null且大于0的套餐，并将其remaining_times减1；当remaining_times减为0时将该套餐状态置为inactive\n" +
                    "   - 如果不存在记次数的套餐（remaining_times都为null），则按start_time最早的套餐优先\n" +
                    "5. 基于选定的订阅生成换电订单，状态为charging（进行中），记录begin_battery_health\n" +
                    "6. 创建支付记录：type=\"swap\"，related_id为换电订单ID，amount=0，created_time为当前时间\n" +
                     "7. 更改电池状态为charging\n" +
                     "8. 在电池存储记录中记录移出时间（removed_time）\n" +
                     "9. 更新槽位状态为available\n" +
                     "10. 完成电池部署记录（event_type: swapout, from_status: in_cabinet, to_status: charging）\n\n" +
                     "返回：创建的换电订单信息"
    )
    @PostMapping("/batteries/take-from-slot")
    public CommonResult<?> takeBatteryFromSlot(
            @RequestParam Long userId,
            @RequestParam Long slotId) {
        try {
            com.chargelink.chargelink.domain.SwapOrder swapOrder = batteryService.takeBatteryFromSlot(userId, slotId);
            return CommonResult.success("电池取出成功，换电订单已创建", swapOrder);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("用户从槽位取出电池失败, userId: {}, slotId: {}", userId, slotId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(
        summary = "用户将电池放回槽位", 
        description = "用户将电池放回换电柜槽位，并完成换电订单（更新支付记录金额为0）。\n\n" +
                     "必需字段：\n" +
                     "- userId: 用户ID\n" +
                     "- slotId: 槽位ID\n" +
                     "- batteryId: 电池ID\n\n" +
                     "流程：\n" +
                     "1. 检查是否存在该用户的该电池的状态为charging的换电订单\n" +
                     "2. 验证槽位状态为available（空闲）\n" +
                     "3. 获取电池信息，记录after_battery_health\n" +
                     "4. 更新换电订单（end_time、after_battery_health、total_amount=0、order_status=completed）\n" +
                     "5. 更新payment记录：查找取出时创建的支付记录，更新amount=0\n" +
                     "6. 更改电池状态为in_cabinet\n" +
                     "7. 增加电池循环次数（total_cycles加1）\n" +
                     "8. 创建电池存储记录（记录存放时间和槽位）\n" +
                     "9. 更新槽位状态为occupied\n" +
                     "10. 完成电池部署记录（event_type: swapin, from_status: charging, to_status: in_cabinet）\n" +
                     "11. 增加用户积分（current_points加3点）\n\n" +
                     "返回：更新后的换电订单信息"
    )
    @PostMapping("/batteries/return-to-slot")
    public CommonResult<?> returnBatteryToSlot(
            @RequestParam Long userId,
            @RequestParam Long slotId,
            @RequestParam Long batteryId) {
        try {
            com.chargelink.chargelink.domain.SwapOrder swapOrder = batteryService.returnBatteryToSlot(userId, slotId, batteryId);
            return CommonResult.success("电池放回成功，换电订单已完成", swapOrder);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("用户将电池放回槽位失败, userId: {}, slotId: {}, batteryId: {}", userId, slotId, batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(
        summary = "支付换电订单", 
        description = "支付换电订单，将订单状态从pending_payment更新为completed。\n\n" +
                     "必需字段：\n" +
                     "- userId: 用户ID\n" +
                     "- orderId: 订单ID\n\n" +
                     "流程：\n" +
                     "1. 验证订单是否存在\n" +
                     "2. 验证订单是否属于该用户\n" +
                     "3. 验证订单状态为pending_payment（待支付）\n" +
                     "4. 处理支付（目前默认直接成功）\n" +
                     "5. 更新订单状态为completed（已完成）\n\n" +
                     "支付服务：\n" +
                     "目前默认支付成功，后续将支持接入支付宝支付服务。\n" +
                     "支付服务集成文档：请参考支付宝支付服务集成文档。\n\n" +
                     "返回：支付成功与否"
    )
    @PostMapping("/batteries/pay-swap-order")
    public CommonResult<?> paySwapOrder(
            @RequestParam Long userId,
            @RequestParam Long orderId) {
        try {
            boolean success = batteryService.paySwapOrder(userId, orderId);
            if (success) {
                return CommonResult.success("支付成功，订单状态已更新为completed");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "支付失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("支付换电订单失败, userId: {}, orderId: {}", userId, orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }





    

    @Operation(summary = "更新电池信息", description = "根据电池ID更新详细信息")
    @PutMapping("/batteries/{batteryId}")
    public CommonResult<?> updateBattery(@PathVariable Long batteryId, @RequestBody Battery battery) {
        try {
            battery.setBatteryId(batteryId);
            int result = batteryService.updateBattery(battery);
            if (result > 0) {
                return CommonResult.success("电池更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新电池失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新电池状态", description = "根据电池ID更新状态")
    @PutMapping("/batteries/{batteryId}/status")
    public CommonResult<?> updateBatteryStatus(@PathVariable Long batteryId, @RequestParam String status) {
        try {
            int result = batteryService.updateBatteryStatus(batteryId, status);
            if (result > 0) {
                return CommonResult.success("电池状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新电池状态失败, batteryId: {}, status: {}", batteryId, status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新电池健康度", description = "根据电池ID更新健康度")
    @PutMapping("/batteries/{batteryId}/health")
    public CommonResult<?> updateBatteryHealth(@PathVariable Long batteryId,
            @RequestParam BigDecimal healthPercentage) {
        try {
            int result = batteryService.updateBatteryHealth(batteryId, healthPercentage);
            if (result > 0) {
                return CommonResult.success("电池健康度更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池健康度更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新电池健康度失败, batteryId: {}, healthPercentage: {}", batteryId, healthPercentage, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "增加循环次数", description = "根据电池ID增加循环次数")
    @PutMapping("/batteries/{batteryId}/increment-cycle")
    public CommonResult<?> incrementCycleCount(@PathVariable Long batteryId) {
        try {
            int result = batteryService.incrementCycleCount(batteryId);
            if (result > 0) {
                return CommonResult.success("电池循环次数增加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池循环次数增加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("增加电池循环次数失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新维护时间", description = "根据电池ID更新最后维护时间")
    @PutMapping("/batteries/{batteryId}/maintenance")
    public CommonResult<?> updateLastMaintenanceDate(@PathVariable Long batteryId) {
        try {
            int result = batteryService.updateLastMaintenanceDate(batteryId);
            if (result > 0) {
                return CommonResult.success("电池维护时间更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池维护时间更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新电池维护时间失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "检查并退役电池", description = "检查电池健康度并自动退役")
    @PutMapping("/batteries/{batteryId}/check-retire")
    public CommonResult<?> retireBatteryIfUnhealthy(
            @PathVariable Long batteryId,
            @RequestParam(required = false) BigDecimal retireThreshold) {
        try {
            boolean retired = batteryService.retireBatteryIfUnhealthy(batteryId, retireThreshold);
            if (retired) {
                return CommonResult.success("电池健康度过低，已自动退役");
            } else {
                return CommonResult.success("电池健康度正常，无需退役");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("检查并退役电池失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除电池", description = "根据电池ID删除指定电池")
    @DeleteMapping("/batteries/{batteryId}")
    public CommonResult<?> deleteBattery(@PathVariable Long batteryId) {
        try {
            int result = batteryService.deleteBattery(batteryId);
            if (result > 0) {
                return CommonResult.success("电池删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除电池失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "分页查询电池", description = "根据条件分页查询电池")
    @GetMapping("/batteries/page")
    public CommonResult<?> getBatteriesByPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long batteryId,
            @RequestParam(required = false) String batteryType,
            @RequestParam(required = false) String status) {
        try {
            // 参数验证
            if (pageNum <= 0) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "页码必须大于0");
            }
            if (pageSize <= 0 || pageSize > 1000) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "每页大小必须在1-1000之间");
            }

            // 查询数据
            List<Battery> batteries = batteryService.getBatteriesByPage(
                    pageNum, pageSize, batteryId, batteryType, status);

            // 查询总数
            int total = batteryService.countBatteriesByCondition(batteryId, batteryType, status);

            // 构建分页结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", batteries);
            result.put("total", total);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            result.put("pages", (int) Math.ceil((double) total / pageSize));

            return CommonResult.success(result);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询电池失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "分页查询电池失败");
        }
    }
}