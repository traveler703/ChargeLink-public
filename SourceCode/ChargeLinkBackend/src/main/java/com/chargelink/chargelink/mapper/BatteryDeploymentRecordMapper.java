package com.chargelink.chargelink.mapper;

import java.util.List;
import java.time.LocalDateTime;
import com.chargelink.chargelink.domain.BatteryDeploymentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BatteryDeploymentRecordMapper {

    List<BatteryDeploymentRecord> getAllDeploymentRecords();

    BatteryDeploymentRecord getDeploymentRecordById(Long recordId);

    List<BatteryDeploymentRecord> getDeploymentRecordsByBatteryId(Long batteryId);

    List<BatteryDeploymentRecord> getDeploymentRecordsByEventType(String eventType);

    List<BatteryDeploymentRecord> getDeploymentRecordsByOperator(@Param("operatorType") String operatorType,
            @Param("operatorId") Long operatorId);

    List<BatteryDeploymentRecord> getDeploymentRecordsByTimeRange(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    BatteryDeploymentRecord getLatestDeploymentRecordByBatteryId(Long batteryId);

    int addDeploymentRecord(BatteryDeploymentRecord deploymentRecord);

    int updateDeploymentRecord(BatteryDeploymentRecord deploymentRecord);

    int deleteDeploymentRecord(Long recordId);

    int deleteDeploymentRecordsByBatteryId(Long batteryId);

    int countDeploymentRecordsByBatteryId(Long batteryId);

    // 添加分页查询方法
    List<BatteryDeploymentRecord> getDeploymentRecordsByPage(@Param("offset") int offset,
            @Param("pageSize") int pageSize,
            @Param("batteryId") Long batteryId,
            @Param("eventType") String eventType,
            @Param("operatorType") String operatorType);

    // 添加统计总数方法
    int countDeploymentRecordsByCondition(@Param("batteryId") Long batteryId,
            @Param("eventType") String eventType,
            @Param("operatorType") String operatorType);

    List<BatteryDeploymentRecord> getDeploymentRecordsByStatusChange(@Param("fromStatus") String fromStatus,
            @Param("toStatus") String toStatus);
}