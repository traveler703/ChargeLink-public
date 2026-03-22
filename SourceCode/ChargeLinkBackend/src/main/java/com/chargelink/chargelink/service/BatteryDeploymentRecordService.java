package com.chargelink.chargelink.service;

import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.BatteryDeploymentRecord;

public interface BatteryDeploymentRecordService {

    List<BatteryDeploymentRecord> getAllDeploymentRecords();

    BatteryDeploymentRecord getDeploymentRecordById(Long recordId);

    List<BatteryDeploymentRecord> getDeploymentRecordsByBatteryId(Long batteryId);

    List<BatteryDeploymentRecord> getDeploymentRecordsByEventType(String eventType);

    List<BatteryDeploymentRecord> getDeploymentRecordsByOperator(String operatorType, Long operatorId);

    List<BatteryDeploymentRecord> getDeploymentRecordsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    BatteryDeploymentRecord getLatestDeploymentRecordByBatteryId(Long batteryId);

    int addDeploymentRecord(BatteryDeploymentRecord deploymentRecord);

    int updateDeploymentRecord(BatteryDeploymentRecord deploymentRecord);

    int deleteDeploymentRecord(Long recordId);

    int deleteDeploymentRecordsByBatteryId(Long batteryId);

    int countDeploymentRecordsByBatteryId(Long batteryId);

    List<BatteryDeploymentRecord> getDeploymentRecordsByStatusChange(String fromStatus, String toStatus);

    boolean recordBatteryDeployment(Long batteryId, String eventType, String fromStatus,
            String toStatus, String operatorType, Long operatorId, String notes);

    // 在接口中添加分页查询方法
    List<BatteryDeploymentRecord> getDeploymentRecordsByPage(int pageNum, int pageSize, Long batteryId,
            String eventType, String operatorType);

    int countDeploymentRecordsByCondition(Long batteryId, String eventType, String operatorType);
}