package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.ChargingPileService;
import com.chargelink.chargelink.domain.ChargingPile;
import com.chargelink.chargelink.DTO.PageResult;

@Slf4j
@Tag(name = "charging-pile", description = "充电桩管理接口")
@RestController
@RequestMapping("/api")
public class ChargingPileController {

    @Autowired
    private ChargingPileService chargingPileService;

    @Operation(summary = "获取所有充电桩", description = "从数据库中获取所有充电桩数据，返回充电桩列表")
    @GetMapping("/charging-piles")
    public CommonResult<?> getAllChargingPiles() {
        try {
            return CommonResult.success(chargingPileService.getAllChargingPiles());
        } catch (Exception e) {
            log.error("获取充电桩列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取充电桩列表失败，请稍后重试");
        }
    }

    @Operation(summary = "分页获取充电桩", description = "分页获取充电桩列表，支持按充电站ID和状态筛选")
    @GetMapping("/charging-piles/page")
    public CommonResult<?> getChargingPilesByPage(
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long stationId,
            @RequestParam(required = false) String status) {
        try {
            PageResult<ChargingPile> pageResult = chargingPileService.getChargingPilesByPage(currentPage, pageSize, stationId, status);
            return CommonResult.success(pageResult);
        } catch (Exception e) {
            log.error("分页获取充电桩列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "分页获取充电桩列表失败，请稍后重试");
        }
    }

    @Operation(summary = "根据ID获取充电桩", description = "根据充电桩ID获取充电桩详细信息")
    @GetMapping("/charging-piles/{deviceId}")
    public CommonResult<?> getChargingPileById(@PathVariable Long deviceId) {
        try {
            ChargingPile chargingPile = chargingPileService.getChargingPileById(deviceId);
            if (chargingPile == null) {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "充电桩不存在，deviceId: " + deviceId);
            }
            return CommonResult.success(chargingPile);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取充电桩信息失败, deviceId: {}", deviceId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取充电桩信息失败");
        }
    }

    @Operation(summary = "根据充电站ID获取充电桩", description = "根据充电站ID获取该站点的所有充电桩")
    @GetMapping("/charging-stations/{stationId}/charging-piles")
    public CommonResult<?> getChargingPilesByStationId(@PathVariable Long stationId) {
        try {
            return CommonResult.success(chargingPileService.getChargingPilesByStationId(stationId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据充电站ID获取充电桩失败, stationId: {}", stationId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取充电站充电桩列表失败");
        }
    }

    @Operation(summary = "添加新充电桩", description = "向数据库中添加一个新充电桩，返回受影响的行数")
    @PostMapping("/charging-piles")
    public CommonResult<?> addChargingPile(@RequestBody ChargingPile chargingPile) {
        try {
            // 参数验证
            if (chargingPile.getStationId() == null) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "充电站ID不能为空");
            }
            if (chargingPile.getDeviceName() == null || chargingPile.getDeviceName().trim().isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "设备名称不能为空");
            }
            if (chargingPile.getStatus() == null) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "设备状态不能为空");
            }

            int result = chargingPileService.addChargingPile(chargingPile);
            if (result > 0) {
                log.info("充电桩添加成功, deviceId: {}", chargingPile.getDeviceId());
                return CommonResult.success("充电桩添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "充电桩添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加充电桩失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "添加充电桩失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新充电桩信息", description = "根据充电桩ID更新充电桩的详细信息，返回受影响的行数")
    @PutMapping("/charging-piles/{deviceId}")
    public CommonResult<?> updateChargingPile(@PathVariable Long deviceId, @RequestBody ChargingPile chargingPile) {
        try {
            // 验证设备是否存在
            ChargingPile existingPile = chargingPileService.getChargingPileById(deviceId);
            if (existingPile == null) {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "充电桩不存在，deviceId: " + deviceId);
            }

            chargingPile.setDeviceId(deviceId);
            int result = chargingPileService.updateChargingPile(chargingPile);
            if (result > 0) {
                log.info("充电桩更新成功, deviceId: {}", deviceId);
                return CommonResult.success("充电桩更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "充电桩更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新充电桩失败, deviceId: {}", deviceId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "更新充电桩失败");
        }
    }

    @Operation(summary = "更新充电桩状态", description = "根据充电桩ID更新充电桩状态")
    @PutMapping("/charging-piles/{deviceId}/status")
    public CommonResult<?> updateChargingPileStatus(@PathVariable Long deviceId, @RequestParam String status) {
        try {
            // 验证设备是否存在
            ChargingPile existingPile = chargingPileService.getChargingPileById(deviceId);
            if (existingPile == null) {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "充电桩不存在，deviceId: " + deviceId);
            }

            // 验证状态参数
            if (status == null || status.trim().isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "状态参数不能为空");
            }

            int result = chargingPileService.updateChargingPileStatus(deviceId, status);
            if (result > 0) {
                log.info("充电桩状态更新成功, deviceId: {}, status: {}", deviceId, status);
                return CommonResult.success("充电桩状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "充电桩状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新充电桩状态失败, deviceId: {}, status: {}", deviceId, status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "更新充电桩状态失败");
        }
    }

    @Operation(summary = "删除充电桩", description = "根据充电桩ID删除指定充电桩，返回受影响的行数")
    @DeleteMapping("/charging-piles/{deviceId}")
    public CommonResult<?> deleteChargingPile(@PathVariable Long deviceId) {
        try {
            // 验证设备是否存在
            ChargingPile existingPile = chargingPileService.getChargingPileById(deviceId);
            if (existingPile == null) {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "充电桩不存在，deviceId: " + deviceId);
            }

            int result = chargingPileService.deleteChargingPile(deviceId);
            if (result > 0) {
                log.info("充电桩删除成功, deviceId: {}", deviceId);
                return CommonResult.success("充电桩删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "充电桩删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除充电桩失败, deviceId: {}", deviceId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "删除充电桩失败");
        }
    }
}