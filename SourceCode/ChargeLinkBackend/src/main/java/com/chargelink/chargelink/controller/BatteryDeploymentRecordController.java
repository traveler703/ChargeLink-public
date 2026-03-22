package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.BatteryDeploymentRecordService;
import com.chargelink.chargelink.domain.BatteryDeploymentRecord;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "battery-deployment-record", description = "电池部署记录管理接口")
@RestController
@RequestMapping("/api")
public class BatteryDeploymentRecordController {

    @Autowired
    private BatteryDeploymentRecordService batteryDeploymentRecordService;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Operation(summary = "获取所有电池部署记录", description = "从数据库中获取所有电池部署记录")
    @GetMapping("/battery-deployment-records")
    public CommonResult<?> getAllDeploymentRecords() {
        try {
            return CommonResult.success(batteryDeploymentRecordService.getAllDeploymentRecords());
        } catch (Exception e) {
            log.error("获取电池部署记录列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据ID获取电池部署记录", description = "根据记录ID获取详细信息")
    @GetMapping("/battery-deployment-records/{recordId}")
    public CommonResult<?> getDeploymentRecordById(@PathVariable Long recordId) {
        try {
            return CommonResult.success(batteryDeploymentRecordService.getDeploymentRecordById(recordId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取电池部署记录失败, recordId: {}", recordId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取电池部署记录失败");
        }
    }

    @Operation(summary = "根据电池ID获取部署记录", description = "根据电池ID获取该电池的所有部署记录")
    @GetMapping("/batteries/{batteryId}/deployment-records")
    public CommonResult<?> getDeploymentRecordsByBatteryId(@PathVariable Long batteryId) {
        try {
            return CommonResult.success(batteryDeploymentRecordService.getDeploymentRecordsByBatteryId(batteryId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据电池ID获取部署记录失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取电池最新部署记录", description = "获取电池的最新部署记录")
    @GetMapping("/batteries/{batteryId}/deployment-records/latest")
    public CommonResult<?> getLatestDeploymentRecordByBatteryId(@PathVariable Long batteryId) {
        try {
            return CommonResult.success(batteryDeploymentRecordService.getLatestDeploymentRecordByBatteryId(batteryId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取电池最新部署记录失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据事件类型获取部署记录", description = "根据事件类型获取部署记录列表")
    @GetMapping("/battery-deployment-records/event-type/{eventType}")
    public CommonResult<?> getDeploymentRecordsByEventType(@PathVariable String eventType) {
        try {
            return CommonResult.success(batteryDeploymentRecordService.getDeploymentRecordsByEventType(eventType));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据事件类型获取部署记录失败, eventType: {}", eventType, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据操作者获取部署记录", description = "根据操作者类型和ID获取部署记录")
    @GetMapping("/battery-deployment-records/operator")
    public CommonResult<?> getDeploymentRecordsByOperator(
            @RequestParam String operatorType,
            @RequestParam Long operatorId) {
        try {
            return CommonResult
                    .success(batteryDeploymentRecordService.getDeploymentRecordsByOperator(operatorType, operatorId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据操作者获取部署记录失败, operatorType: {}, operatorId: {}", operatorType, operatorId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据时间范围获取部署记录", description = "根据开始时间和结束时间获取部署记录")
    @GetMapping("/battery-deployment-records/time-range")
    public CommonResult<?> getDeploymentRecordsByTimeRange(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, DATE_TIME_FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endTime, DATE_TIME_FORMATTER);
            return CommonResult.success(batteryDeploymentRecordService.getDeploymentRecordsByTimeRange(start, end));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据时间范围获取部署记录失败, startTime: {}, endTime: {}", startTime, endTime, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据状态变更获取部署记录", description = "根据状态变更获取部署记录")
    @GetMapping("/battery-deployment-records/status-change")
    public CommonResult<?> getDeploymentRecordsByStatusChange(
            @RequestParam String fromStatus,
            @RequestParam String toStatus) {
        try {
            return CommonResult
                    .success(batteryDeploymentRecordService.getDeploymentRecordsByStatusChange(fromStatus, toStatus));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据状态变更获取部署记录失败, fromStatus: {}, toStatus: {}", fromStatus, toStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计电池部署记录数量", description = "根据电池ID统计部署记录数量")
    @GetMapping("/batteries/{batteryId}/deployment-records/count")
    public CommonResult<?> countDeploymentRecordsByBatteryId(@PathVariable Long batteryId) {
        try {
            int count = batteryDeploymentRecordService.countDeploymentRecordsByBatteryId(batteryId);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计电池部署记录数量失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }


    @Operation(summary = "记录电池部署事件", description = "快速记录电池部署事件")
    @PostMapping("/battery-deployment-records/quick-record")
    public CommonResult<?> recordBatteryDeployment(
            @RequestParam Long batteryId,
            @RequestParam String eventType,
            @RequestParam String fromStatus,
            @RequestParam String toStatus,
            @RequestParam String operatorType,
            @RequestParam Long operatorId,
            @RequestParam(required = false) String notes) {
        try {
            boolean success = batteryDeploymentRecordService.recordBatteryDeployment(
                    batteryId, eventType, fromStatus, toStatus, operatorType, operatorId, notes);
            if (success) {
                return CommonResult.success("电池部署事件记录成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池部署事件记录失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("记录电池部署事件失败, batteryId: {}, eventType: {}", batteryId, eventType, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新电池部署记录", description = "根据记录ID更新详细信息")
    @PutMapping("/battery-deployment-records/{recordId}")
    public CommonResult<?> updateDeploymentRecord(@PathVariable Long recordId,
            @RequestBody BatteryDeploymentRecord deploymentRecord) {
        try {
            deploymentRecord.setRecordId(recordId);
            int result = batteryDeploymentRecordService.updateDeploymentRecord(deploymentRecord);
            if (result > 0) {
                return CommonResult.success("电池部署记录更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池部署记录更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新电池部署记录失败, recordId: {}", recordId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除电池部署记录", description = "根据记录ID删除指定部署记录")
    @DeleteMapping("/battery-deployment-records/{recordId}")
    public CommonResult<?> deleteDeploymentRecord(@PathVariable Long recordId) {
        try {
            int result = batteryDeploymentRecordService.deleteDeploymentRecord(recordId);
            if (result > 0) {
                return CommonResult.success("电池部署记录删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池部署记录删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除电池部署记录失败, recordId: {}", recordId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除电池所有部署记录", description = "根据电池ID删除该电池的所有部署记录")
    @DeleteMapping("/batteries/{batteryId}/deployment-records")
    public CommonResult<?> deleteDeploymentRecordsByBatteryId(@PathVariable Long batteryId) {
        try {
            int result = batteryDeploymentRecordService.deleteDeploymentRecordsByBatteryId(batteryId);
            return CommonResult.success("删除成功，共删除 " + result + " 条部署记录");
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除电池部署记录失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    // 添加分页查询接口
    @Operation(summary = "分页查询电池部署记录", description = "根据条件分页查询电池部署记录")
    @GetMapping("/battery-deployment-records/page")
    public CommonResult<?> getDeploymentRecordsByPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long batteryId,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String operatorType) {
        try {
            // 参数验证
            if (pageNum <= 0) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "页码必须大于0");
            }
            if (pageSize <= 0 || pageSize > 1000) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "每页大小必须在1-1000之间");
            }

            // 查询数据
            List<BatteryDeploymentRecord> records = batteryDeploymentRecordService.getDeploymentRecordsByPage(
                    pageNum, pageSize, batteryId, eventType, operatorType);

            // 查询总数
            int total = batteryDeploymentRecordService.countDeploymentRecordsByCondition(batteryId, eventType,
                    operatorType);

            // 构建分页结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", records);
            result.put("total", total);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            result.put("pages", (int) Math.ceil((double) total / pageSize));

            return CommonResult.success(result);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询电池部署记录失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "分页查询电池部署记录失败");
        }
    }
}