package com.chargelink.chargelink.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import com.chargelink.chargelink.domain.BatteryStorageRecord;

public interface BatteryStorageRecordService {

    List<BatteryStorageRecord> getAllStorageRecords();

    BatteryStorageRecord getStorageRecordById(Long recordId);

    List<BatteryStorageRecord> getStorageRecordsByBatteryId(Long batteryId);

    List<BatteryStorageRecord> getStorageRecordsBySlotId(Long slotId);

    BatteryStorageRecord getCurrentStorageRecordByBatteryId(Long batteryId);

    BatteryStorageRecord getCurrentStorageRecordBySlotId(Long slotId);

    List<BatteryStorageRecord> getStorageRecordsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<BatteryStorageRecord> getActiveStorageRecords();

    List<BatteryStorageRecord> getStorageRecordsByCabinetId(Long cabinetId);

    int addStorageRecord(BatteryStorageRecord storageRecord);

    int completeStorageRecord(Long recordId, LocalDateTime removedTime);

    int countActiveStorageRecordsByBatteryId(Long batteryId);

    List<BatteryStorageRecord> getStorageRecordsWithDuration(Long minDuration, Long maxDuration);

    /**
     * 分页查询电池存放记录
     */
    Map<String, Object> getStorageRecordsByPage(Integer pageNum, Integer pageSize,
            Long batteryId, Long slotId,
            Long cabinetId, String status);
}