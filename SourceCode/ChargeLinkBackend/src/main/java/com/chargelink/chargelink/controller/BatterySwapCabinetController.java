package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.BatterySwapCabinetService;
import com.chargelink.chargelink.domain.BatterySwapCabinet;
import com.chargelink.chargelink.DTO.PageResult;

@Slf4j
@Tag(name = "battery-swap-cabinet", description = "换电柜管理接口")
@RestController
@RequestMapping("/api")
public class BatterySwapCabinetController {

    @Autowired
    private BatterySwapCabinetService batterySwapCabinetService;

    @Operation(summary = "获取所有换电柜", description = "从数据库中获取所有换电柜数据")
    @GetMapping("/battery-swap-cabinets")
    public CommonResult<?> getAllBatterySwapCabinets() {
        try {
            return CommonResult.success(batterySwapCabinetService.getAllBatterySwapCabinets());
        } catch (Exception e) {
            log.error("获取换电柜列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "分页获取换电柜", description = "分页获取换电柜列表，支持按充电站ID和状态筛选")
    @GetMapping("/battery-swap-cabinets/page")
    public CommonResult<?> getBatterySwapCabinetsByPage(
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long stationId,
            @RequestParam(required = false) String status) {
        try {
            PageResult<BatterySwapCabinet> pageResult = batterySwapCabinetService.getBatterySwapCabinetsByPage(currentPage, pageSize, stationId, status);
            return CommonResult.success(pageResult);
        } catch (Exception e) {
            log.error("分页获取换电柜列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "分页获取换电柜列表失败，请稍后重试");
        }
    }

    @Operation(summary = "根据ID获取换电柜", description = "根据换电柜ID获取详细信息")
    @GetMapping("/battery-swap-cabinets/{deviceId}")
    public CommonResult<?> getBatterySwapCabinetById(@PathVariable Long deviceId) {
        try {
            return CommonResult.success(batterySwapCabinetService.getBatterySwapCabinetById(deviceId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取换电柜信息失败, deviceId: {}", deviceId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取换电柜信息失败");
        }
    }

    @Operation(summary = "根据充电站ID获取换电柜", description = "根据充电站ID获取该站点的所有换电柜")
    @GetMapping("/charging-stations/{stationId}/battery-swap-cabinets")
    public CommonResult<?> getBatterySwapCabinetsByStationId(@PathVariable Long stationId) {
        try {
            return CommonResult.success(batterySwapCabinetService.getBatterySwapCabinetsByStationId(stationId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据充电站ID获取换电柜失败, stationId: {}", stationId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "添加新换电柜", description = "向数据库中添加一个新换电柜")
    @PostMapping("/battery-swap-cabinets")
    public CommonResult<?> addBatterySwapCabinet(@RequestBody BatterySwapCabinet batterySwapCabinet) {
        try {
            int result = batterySwapCabinetService.addBatterySwapCabinet(batterySwapCabinet);
            if (result > 0) {
                return CommonResult.success("换电柜添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电柜添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加换电柜失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新换电柜信息", description = "根据换电柜ID更新详细信息")
    @PutMapping("/battery-swap-cabinets/{deviceId}")
    public CommonResult<?> updateBatterySwapCabinet(@PathVariable Long deviceId, @RequestBody BatterySwapCabinet batterySwapCabinet) {
        try {
            batterySwapCabinet.setDeviceId(deviceId);
            int result = batterySwapCabinetService.updateBatterySwapCabinet(batterySwapCabinet);
            if (result > 0) {
                return CommonResult.success("换电柜更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电柜更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新换电柜失败, deviceId: {}", deviceId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新换电柜状态", description = "根据换电柜ID更新状态")
    @PutMapping("/battery-swap-cabinets/{deviceId}/status")
    public CommonResult<?> updateBatterySwapCabinetStatus(@PathVariable Long deviceId, @RequestParam String status) {
        try {
            int result = batterySwapCabinetService.updateBatterySwapCabinetStatus(deviceId, status);
            if (result > 0) {
                return CommonResult.success("换电柜状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电柜状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新换电柜状态失败, deviceId: {}, status: {}", deviceId, status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新可用槽位", description = "根据换电柜ID更新可用槽位数量")
    @PutMapping("/battery-swap-cabinets/{deviceId}/available-slots")
    public CommonResult<?> updateAvailableSlots(@PathVariable Long deviceId, @RequestParam Integer availableSlots) {
        try {
            int result = batterySwapCabinetService.updateAvailableSlots(deviceId, availableSlots);
            if (result > 0) {
                return CommonResult.success("可用槽位更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "可用槽位更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新可用槽位失败, deviceId: {}, availableSlots: {}", deviceId, availableSlots, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除换电柜", description = "根据换电柜ID删除指定换电柜")
    @DeleteMapping("/battery-swap-cabinets/{deviceId}")
    public CommonResult<?> deleteBatterySwapCabinet(@PathVariable Long deviceId) {
        try {
            int result = batterySwapCabinetService.deleteBatterySwapCabinet(deviceId);
            if (result > 0) {
                return CommonResult.success("换电柜删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "换电柜删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除换电柜失败, deviceId: {}", deviceId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}