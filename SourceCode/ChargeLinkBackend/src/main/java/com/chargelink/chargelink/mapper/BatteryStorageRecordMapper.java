package com.chargelink.chargelink.mapper;

import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.BatteryStorageRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BatteryStorageRecordMapper {

    List<BatteryStorageRecord> getAllStorageRecords();

    BatteryStorageRecord getStorageRecordById(Long recordId);

    List<BatteryStorageRecord> getStorageRecordsByBatteryId(Long batteryId);

    List<BatteryStorageRecord> getStorageRecordsBySlotId(Long slotId);

    BatteryStorageRecord getCurrentStorageRecordByBatteryId(Long batteryId);

    BatteryStorageRecord getCurrentStorageRecordBySlotId(Long slotId);

    List<BatteryStorageRecord> getStorageRecordsByTimeRange(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    List<BatteryStorageRecord> getActiveStorageRecords();

    List<BatteryStorageRecord> getStorageRecordsByCabinetId(Long cabinetId);

    int addStorageRecord(BatteryStorageRecord storageRecord);

    int completeStorageRecord(@Param("recordId") Long recordId, @Param("removedTime") LocalDateTime removedTime);

    int countActiveStorageRecordsByBatteryId(Long batteryId);

    List<BatteryStorageRecord> getStorageRecordsWithDuration(@Param("minDuration") Long minDuration,
            @Param("maxDuration") Long maxDuration);

    // 分页查询电池存放记录
    List<BatteryStorageRecord> getStorageRecordsByPage(@Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize,
            @Param("batteryId") Long batteryId,
            @Param("slotId") Long slotId,
            @Param("status") String status);

    // 统计分页查询的总数
    int countStorageRecordsByCondition(@Param("batteryId") Long batteryId,
            @Param("slotId") Long slotId,
            @Param("status") String status);
}