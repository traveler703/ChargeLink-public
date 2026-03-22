package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.SlotService;
import com.chargelink.chargelink.domain.Slot;

@Slf4j
@Tag(name = "slot", description = "槽位管理接口")
@RestController
@RequestMapping("/api")
public class SlotController {

    @Autowired
    private SlotService slotService;

    @Operation(summary = "获取所有槽位", description = "从数据库中获取所有槽位数据")
    @GetMapping("/slots")
    public CommonResult<?> getAllSlots() {
        try {
            return CommonResult.success(slotService.getAllSlots());
        } catch (Exception e) {
            log.error("获取槽位列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据ID获取槽位", description = "根据槽位ID获取详细信息")
    @GetMapping("/slots/{slotId}")
    public CommonResult<?> getSlotById(@PathVariable Long slotId) {
        try {
            return CommonResult.success(slotService.getSlotById(slotId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取槽位信息失败, slotId: {}", slotId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取槽位信息失败");
        }
    }

    @Operation(summary = "根据换电柜ID获取槽位", description = "根据换电柜ID获取该换电柜的所有槽位")
    @GetMapping("/battery-swap-cabinets/{cabinetId}/slots")
    public CommonResult<?> getSlotsByCabinetId(@PathVariable Long cabinetId) {
        try {
            return CommonResult.success(slotService.getSlotsByCabinetId(cabinetId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据换电柜ID获取槽位失败, cabinetId: {}", cabinetId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据换电柜ID和槽位编号获取槽位", description = "根据换电柜ID和槽位编号获取特定槽位")
    @GetMapping("/battery-swap-cabinets/{cabinetId}/slots/{slotNumber}")
    public CommonResult<?> getSlotByCabinetIdAndNumber(
            @PathVariable Long cabinetId, 
            @PathVariable Integer slotNumber) {
        try {
            return CommonResult.success(slotService.getSlotByCabinetIdAndNumber(cabinetId, slotNumber));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取槽位信息失败, cabinetId: {}, slotNumber: {}", cabinetId, slotNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取槽位信息失败");
        }
    }

    @Operation(summary = "统计可用槽位", description = "统计换电柜的可用槽位数量")
    @GetMapping("/battery-swap-cabinets/{cabinetId}/available-slots-count")
    public CommonResult<?> countAvailableSlotsByCabinetId(@PathVariable Long cabinetId) {
        try {
            int count = slotService.countAvailableSlotsByCabinetId(cabinetId);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计可用槽位失败, cabinetId: {}", cabinetId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "添加新槽位", description = "向数据库中添加一个新槽位")
    @PostMapping("/slots")
    public CommonResult<?> addSlot(@RequestBody Slot slot) {
        try {
            int result = slotService.addSlot(slot);
            if (result > 0) {
                return CommonResult.success("槽位添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "槽位添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "参数验证失败：" + e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage(), e);
            String errorMsg = e.getMessage() != null ? e.getMessage() : "未知业务错误";
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "操作失败：" + errorMsg);
        } catch (Exception e) {
            log.error("添加槽位失败", e);
            String errorMsg = e.getMessage() != null ? e.getMessage() : "系统错误";
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "添加槽位失败：" + errorMsg);
        }
    }

    @Operation(summary = "更新槽位信息", description = "根据槽位ID更新详细信息")
    @PutMapping("/slots/{slotId}")
    public CommonResult<?> updateSlot(@PathVariable Long slotId, @RequestBody Slot slot) {
        try {
            slot.setSlotId(slotId);
            int result = slotService.updateSlot(slot);
            if (result > 0) {
                return CommonResult.success("槽位更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "槽位更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新槽位失败, slotId: {}", slotId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新槽位状态", description = "根据槽位ID更新状态")
    @PutMapping("/slots/{slotId}/status")
    public CommonResult<?> updateSlotStatus(@PathVariable Long slotId, @RequestParam String slotStatus) {
        try {
            int result = slotService.updateSlotStatus(slotId, slotStatus);
            if (result > 0) {
                return CommonResult.success("槽位状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "槽位状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新槽位状态失败, slotId: {}, slotStatus: {}", slotId, slotStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新门锁状态", description = "根据槽位ID更新门锁状态")
    @PutMapping("/slots/{slotId}/door-lock")
    public CommonResult<?> updateDoorLockStatus(@PathVariable Long slotId, @RequestParam String doorLockStatus) {
        try {
            int result = slotService.updateDoorLockStatus(slotId, doorLockStatus);
            if (result > 0) {
                return CommonResult.success("门锁状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "门锁状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新门锁状态失败, slotId: {}, doorLockStatus: {}", slotId, doorLockStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除槽位", description = "根据槽位ID删除指定槽位")
    @DeleteMapping("/slots/{slotId}")
    public CommonResult<?> deleteSlot(@PathVariable Long slotId) {
        try {
            int result = slotService.deleteSlot(slotId);
            if (result > 0) {
                return CommonResult.success("槽位删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "槽位删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除槽位失败, slotId: {}", slotId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除换电柜所有槽位", description = "根据换电柜ID删除该换电柜的所有槽位")
    @DeleteMapping("/battery-swap-cabinets/{cabinetId}/slots")
    public CommonResult<?> deleteSlotsByCabinetId(@PathVariable Long cabinetId) {
        try {
            int result = slotService.deleteSlotsByCabinetId(cabinetId);
            return CommonResult.success("删除成功，共删除 " + result + " 个槽位");
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除换电柜槽位失败, cabinetId: {}", cabinetId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取槽位当前存放的电池ID", description = "根据槽位ID获取该槽位当前存放的电池ID，如果没有电池返回-1")
    @GetMapping("/slots/{slotId}/battery-id")
    public CommonResult<?> getBatteryIdBySlotId(@PathVariable Long slotId) {
        try {
            Long batteryId = slotService.getBatteryIdBySlotId(slotId);
            return CommonResult.success(batteryId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取槽位电池ID失败, slotId: {}", slotId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}