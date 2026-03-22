package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.BatteryStorageRecordService;
import com.chargelink.chargelink.domain.BatteryStorageRecord;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Slf4j
@Tag(name = "battery-storage-record", description = "电池存放记录管理接口")
@RestController
@RequestMapping("/api")
public class BatteryStorageRecordController {

    @Autowired
    private BatteryStorageRecordService batteryStorageRecordService;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Operation(summary = "获取所有电池存放记录", description = "从数据库中获取所有电池存放记录")
    @GetMapping("/battery-storage-records")
    public CommonResult<?> getAllStorageRecords() {
        try {
            return CommonResult.success(batteryStorageRecordService.getAllStorageRecords());
        } catch (Exception e) {
            log.error("获取电池存放记录列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据ID获取电池存放记录", description = "根据记录ID获取详细信息")
    @GetMapping("/battery-storage-records/{recordId}")
    public CommonResult<?> getStorageRecordById(@PathVariable Long recordId) {
        try {
            return CommonResult.success(batteryStorageRecordService.getStorageRecordById(recordId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取电池存放记录失败, recordId: {}", recordId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取电池存放记录失败");
        }
    }

    @Operation(summary = "根据电池ID获取存放记录", description = "根据电池ID获取该电池的所有存放记录")
    @GetMapping("/batteries/{batteryId}/storage-records")
    public CommonResult<?> getStorageRecordsByBatteryId(@PathVariable Long batteryId) {
        try {
            return CommonResult.success(batteryStorageRecordService.getStorageRecordsByBatteryId(batteryId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据电池ID获取存放记录失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据槽位ID获取存放记录", description = "根据槽位ID获取该槽位的所有存放记录")
    @GetMapping("/slots/{slotId}/storage-records")
    public CommonResult<?> getStorageRecordsBySlotId(@PathVariable Long slotId) {
        try {
            return CommonResult.success(batteryStorageRecordService.getStorageRecordsBySlotId(slotId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据槽位ID获取存放记录失败, slotId: {}", slotId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取电池当前存放记录", description = "获取电池的当前存放记录")
    @GetMapping("/batteries/{batteryId}/storage-records/current")
    public CommonResult<?> getCurrentStorageRecordByBatteryId(@PathVariable Long batteryId) {
        try {
            return CommonResult.success(batteryStorageRecordService.getCurrentStorageRecordByBatteryId(batteryId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取电池当前存放记录失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取槽位当前存放记录", description = "获取槽位的当前存放记录")
    @GetMapping("/slots/{slotId}/storage-records/current")
    public CommonResult<?> getCurrentStorageRecordBySlotId(@PathVariable Long slotId) {
        try {
            return CommonResult.success(batteryStorageRecordService.getCurrentStorageRecordBySlotId(slotId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取槽位当前存放记录失败, slotId: {}", slotId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取活跃存放记录", description = "获取所有未完成的活跃存放记录")
    @GetMapping("/battery-storage-records/active")
    public CommonResult<?> getActiveStorageRecords() {
        try {
            return CommonResult.success(batteryStorageRecordService.getActiveStorageRecords());
        } catch (Exception e) {
            log.error("获取活跃存放记录失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据换电柜ID获取存放记录", description = "根据换电柜ID获取该换电柜的所有存放记录")
    @GetMapping("/battery-swap-cabinets/{cabinetId}/storage-records")
    public CommonResult<?> getStorageRecordsByCabinetId(@PathVariable Long cabinetId) {
        try {
            return CommonResult.success(batteryStorageRecordService.getStorageRecordsByCabinetId(cabinetId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据换电柜ID获取存放记录失败, cabinetId: {}", cabinetId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据时间范围获取存放记录", description = "根据开始时间和结束时间获取存放记录")
    @GetMapping("/battery-storage-records/time-range")
    public CommonResult<?> getStorageRecordsByTimeRange(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, DATE_TIME_FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endTime, DATE_TIME_FORMATTER);
            return CommonResult.success(batteryStorageRecordService.getStorageRecordsByTimeRange(start, end));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据时间范围获取存放记录失败, startTime: {}, endTime: {}", startTime, endTime, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据存放时长获取存放记录", description = "根据存放时长范围获取存放记录")
    @GetMapping("/battery-storage-records/duration")
    public CommonResult<?> getStorageRecordsWithDuration(
            @RequestParam(required = false) Long minDuration,
            @RequestParam(required = false) Long maxDuration) {
        try {
            return CommonResult
                    .success(batteryStorageRecordService.getStorageRecordsWithDuration(minDuration, maxDuration));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据存放时长获取存放记录失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计活跃存放记录数量", description = "根据电池ID统计活跃存放记录数量")
    @GetMapping("/batteries/{batteryId}/storage-records/active-count")
    public CommonResult<?> countActiveStorageRecordsByBatteryId(@PathVariable Long batteryId) {
        try {
            int count = batteryStorageRecordService.countActiveStorageRecordsByBatteryId(batteryId);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计活跃存放记录数量失败, batteryId: {}", batteryId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }


    @Operation(summary = "分页查询电池存放记录", description = "根据条件分页查询电池存放记录")
    @GetMapping("/battery-storage-records/page")
    public CommonResult<?> getStorageRecordsByPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long batteryId,
            @RequestParam(required = false) Long slotId,
            @RequestParam(required = false) String status) {
        try {
            Map<String, Object> result = batteryStorageRecordService.getStorageRecordsByPage(
                    pageNum, pageSize, batteryId, slotId, null, status);
            return CommonResult.success(result);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询电池存放记录失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "新增电池存放记录", description = "创建一条新的电池存放记录（电池入柜）")
    @PostMapping("/battery-storage-records")
    public CommonResult<?> addStorageRecord(@RequestBody BatteryStorageRecord storageRecord) {
        try {
            log.info("新增电池存放记录: batteryId={}, slotId={}", storageRecord.getBatteryId(), storageRecord.getSlotId());
            int result = batteryStorageRecordService.addStorageRecord(storageRecord);
            if (result > 0) {
                return CommonResult.success("电池存放记录创建成功");
            } else {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "电池存放记录创建失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("新增电池存放记录失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "电池入柜", description = "将电池放入指定槽位")
    @PostMapping("/battery-storage-records/store")
    public CommonResult<?> storeBattery(
            @RequestParam Long slotId,
            @RequestParam Long batteryId) {
        try {
            log.info("电池入柜: slotId={}, batteryId={}", slotId, batteryId);
            BatteryStorageRecord record = new BatteryStorageRecord();
            record.setSlotId(slotId);
            record.setBatteryId(batteryId);
            record.setStoredTime(LocalDateTime.now());
            int result = batteryStorageRecordService.addStorageRecord(record);
            if (result > 0) {
                return CommonResult.success("电池入柜成功");
            } else {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "电池入柜失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("电池入柜失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "电池出柜", description = "将电池从槽位移出")
    @PostMapping("/battery-storage-records/remove")
    public CommonResult<?> removeBattery(
            @RequestParam Long slotId,
            @RequestParam Long batteryId) {
        try {
            log.info("电池出柜: slotId={}, batteryId={}", slotId, batteryId);
            BatteryStorageRecord currentRecord = batteryStorageRecordService.getCurrentStorageRecordBySlotId(slotId);
            if (currentRecord == null) {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "该槽位没有电池");
            }
            if (!currentRecord.getBatteryId().equals(batteryId)) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "电池ID不匹配");
            }
            int result = batteryStorageRecordService.completeStorageRecord(currentRecord.getRecordId(), LocalDateTime.now());
            if (result > 0) {
                return CommonResult.success("电池出柜成功");
            } else {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "电池出柜失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("电池出柜失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "电池转移", description = "将电池从一个槽位转移到另一个槽位")
    @PostMapping("/battery-storage-records/transfer")
    public CommonResult<?> transferBattery(
            @RequestParam Long fromSlotId,
            @RequestParam Long toSlotId,
            @RequestParam Long batteryId) {
        try {
            log.info("电池转移: fromSlotId={}, toSlotId={}, batteryId={}", fromSlotId, toSlotId, batteryId);
            // 1. 完成原槽位的存放记录
            BatteryStorageRecord currentRecord = batteryStorageRecordService.getCurrentStorageRecordBySlotId(fromSlotId);
            if (currentRecord == null || !currentRecord.getBatteryId().equals(batteryId)) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "原槽位没有该电池");
            }
            batteryStorageRecordService.completeStorageRecord(currentRecord.getRecordId(), LocalDateTime.now());
            
            // 2. 在新槽位创建新的存放记录
            BatteryStorageRecord newRecord = new BatteryStorageRecord();
            newRecord.setSlotId(toSlotId);
            newRecord.setBatteryId(batteryId);
            newRecord.setStoredTime(LocalDateTime.now());
            int result = batteryStorageRecordService.addStorageRecord(newRecord);
            if (result > 0) {
                return CommonResult.success("电池转移成功");
            } else {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "电池转移失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("电池转移失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "完成存放记录", description = "标记存放记录为已完成（电池出柜）")
    @PutMapping("/battery-storage-records/{recordId}/complete")
    public CommonResult<?> completeStorageRecord(
            @PathVariable Long recordId,
            @RequestParam String removedTime) {
        try {
            log.info("完成存放记录: recordId={}, removedTime={}", recordId, removedTime);
            LocalDateTime time = LocalDateTime.parse(removedTime, DATE_TIME_FORMATTER);
            int result = batteryStorageRecordService.completeStorageRecord(recordId, time);
            if (result > 0) {
                return CommonResult.success("存放记录已完成");
            } else {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "存放记录不存在");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("完成存放记录失败, recordId: {}", recordId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}