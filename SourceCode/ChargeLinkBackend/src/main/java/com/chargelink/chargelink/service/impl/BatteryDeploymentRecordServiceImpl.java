package com.chargelink.chargelink.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.BatteryDeploymentRecord;
import com.chargelink.chargelink.mapper.BatteryDeploymentRecordMapper;
import com.chargelink.chargelink.mapper.BatteryMapper;
import com.chargelink.chargelink.service.BatteryDeploymentRecordService;

@Slf4j
@Service
public class BatteryDeploymentRecordServiceImpl implements BatteryDeploymentRecordService {

    @Autowired
    private BatteryDeploymentRecordMapper batteryDeploymentRecordMapper;

    @Autowired
    private BatteryMapper batteryMapper;

    @Override
    public List<BatteryDeploymentRecord> getAllDeploymentRecords() {
        try {
            log.info("获取所有电池部署记录");
            return batteryDeploymentRecordMapper.getAllDeploymentRecords();
        } catch (Exception e) {
            log.error("获取电池部署记录列表失败", e);
            throw new RuntimeException("获取电池部署记录列表失败: " + e.getMessage());
        }
    }

    @Override
    public BatteryDeploymentRecord getDeploymentRecordById(Long recordId) {
        try {
            log.info("根据ID获取电池部署记录, recordId: {}", recordId);
            if (recordId == null || recordId <= 0) {
                throw new IllegalArgumentException("记录ID不能为空或小于等于0");
            }

            BatteryDeploymentRecord record = batteryDeploymentRecordMapper.getDeploymentRecordById(recordId);
            if (record == null) {
                throw new RuntimeException("电池部署记录不存在，recordId: " + recordId);
            }
            return record;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取电池部署记录失败, recordId: {}", recordId, e);
            throw new RuntimeException("获取电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryDeploymentRecord> getDeploymentRecordsByBatteryId(Long batteryId) {
        try {
            log.info("根据电池ID获取部署记录, batteryId: {}", batteryId);
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }

            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }

            return batteryDeploymentRecordMapper.getDeploymentRecordsByBatteryId(batteryId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据电池ID获取部署记录失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("获取电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryDeploymentRecord> getDeploymentRecordsByEventType(String eventType) {
        try {
            log.info("根据事件类型获取部署记录, eventType: {}", eventType);
            if (eventType == null || eventType.trim().isEmpty()) {
                throw new IllegalArgumentException("事件类型不能为空");
            }

            return batteryDeploymentRecordMapper.getDeploymentRecordsByEventType(eventType);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据事件类型获取部署记录失败, eventType: {}", eventType, e);
            throw new RuntimeException("获取电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryDeploymentRecord> getDeploymentRecordsByOperator(String operatorType, Long operatorId) {
        try {
            log.info("根据操作者获取部署记录, operatorType: {}, operatorId: {}", operatorType, operatorId);
            if (operatorType == null || operatorType.trim().isEmpty()) {
                throw new IllegalArgumentException("操作者类型不能为空");
            }
            if (operatorId == null || operatorId <= 0) {
                throw new IllegalArgumentException("操作者ID不能为空或小于等于0");
            }

            return batteryDeploymentRecordMapper.getDeploymentRecordsByOperator(operatorType, operatorId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据操作者获取部署记录失败, operatorType: {}, operatorId: {}", operatorType, operatorId, e);
            throw new RuntimeException("获取电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryDeploymentRecord> getDeploymentRecordsByTimeRange(LocalDateTime startTime,
            LocalDateTime endTime) {
        try {
            log.info("根据时间范围获取部署记录, startTime: {}, endTime: {}", startTime, endTime);
            if (startTime == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endTime == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startTime.isAfter(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }

            return batteryDeploymentRecordMapper.getDeploymentRecordsByTimeRange(startTime, endTime);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据时间范围获取部署记录失败, startTime: {}, endTime: {}", startTime, endTime, e);
            throw new RuntimeException("获取电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    public BatteryDeploymentRecord getLatestDeploymentRecordByBatteryId(Long batteryId) {
        try {
            log.info("获取电池最新部署记录, batteryId: {}", batteryId);
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }

            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }

            BatteryDeploymentRecord record = batteryDeploymentRecordMapper
                    .getLatestDeploymentRecordByBatteryId(batteryId);
            if (record == null) {
                throw new RuntimeException("电池没有部署记录，batteryId: " + batteryId);
            }
            return record;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取电池最新部署记录失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("获取电池最新部署记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addDeploymentRecord(BatteryDeploymentRecord deploymentRecord) {
        try {
            log.info("添加电池部署记录, batteryId: {}, eventType: {}",
                    deploymentRecord.getBatteryId(), deploymentRecord.getEventType());

            // 参数验证
            validateDeploymentRecord(deploymentRecord);

            // 验证电池是否存在
            if (batteryMapper.getBatteryById(deploymentRecord.getBatteryId()) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + deploymentRecord.getBatteryId());
            }

            // 设置默认事件时间
            if (deploymentRecord.getEventTime() == null) {
                deploymentRecord.setEventTime(LocalDateTime.now());
            }

            int result = batteryDeploymentRecordMapper.addDeploymentRecord(deploymentRecord);
            log.info("电池部署记录添加成功, recordId: {}", deploymentRecord.getRecordId());
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("部署记录参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加电池部署记录失败: {}", deploymentRecord, e);
            throw new RuntimeException("添加电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateDeploymentRecord(BatteryDeploymentRecord deploymentRecord) {
        try {
            log.info("更新电池部署记录, recordId: {}", deploymentRecord.getRecordId());

            // 参数验证
            validateDeploymentRecord(deploymentRecord);

            // 验证记录是否存在
            BatteryDeploymentRecord existing = batteryDeploymentRecordMapper
                    .getDeploymentRecordById(deploymentRecord.getRecordId());
            if (existing == null) {
                throw new RuntimeException("电池部署记录不存在，recordId: " + deploymentRecord.getRecordId());
            }

            // 验证电池是否存在
            if (batteryMapper.getBatteryById(deploymentRecord.getBatteryId()) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + deploymentRecord.getBatteryId());
            }

            int result = batteryDeploymentRecordMapper.updateDeploymentRecord(deploymentRecord);
            log.info("电池部署记录更新成功, recordId: {}", deploymentRecord.getRecordId());
            return result;
        } catch (Exception e) {
            log.error("更新电池部署记录失败, recordId: {}", deploymentRecord.getRecordId(), e);
            throw new RuntimeException("更新电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteDeploymentRecord(Long recordId) {
        try {
            log.info("删除电池部署记录, recordId: {}", recordId);

            if (recordId == null || recordId <= 0) {
                throw new IllegalArgumentException("记录ID不能为空或小于等于0");
            }

            // 验证记录是否存在
            BatteryDeploymentRecord existing = batteryDeploymentRecordMapper.getDeploymentRecordById(recordId);
            if (existing == null) {
                throw new RuntimeException("电池部署记录不存在，recordId: " + recordId);
            }

            int result = batteryDeploymentRecordMapper.deleteDeploymentRecord(recordId);
            log.info("电池部署记录删除成功, recordId: {}", recordId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除电池部署记录失败, recordId: {}", recordId, e);
            throw new RuntimeException("删除电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteDeploymentRecordsByBatteryId(Long batteryId) {
        try {
            log.info("删除电池的所有部署记录, batteryId: {}", batteryId);

            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }

            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }

            int result = batteryDeploymentRecordMapper.deleteDeploymentRecordsByBatteryId(batteryId);
            log.info("电池部署记录批量删除成功, batteryId: {}, 删除数量: {}", batteryId, result);
            return result;
        } catch (Exception e) {
            log.error("删除电池部署记录失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("删除电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    public int countDeploymentRecordsByBatteryId(Long batteryId) {
        try {
            log.info("统计电池部署记录数量, batteryId: {}", batteryId);

            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }

            return batteryDeploymentRecordMapper.countDeploymentRecordsByBatteryId(batteryId);
        } catch (Exception e) {
            log.error("统计电池部署记录数量失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("统计电池部署记录数量失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryDeploymentRecord> getDeploymentRecordsByStatusChange(String fromStatus, String toStatus) {
        try {
            log.info("根据状态变更获取部署记录, fromStatus: {}, toStatus: {}", fromStatus, toStatus);

            if (fromStatus == null || fromStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("原状态不能为空");
            }
            if (toStatus == null || toStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("目标状态不能为空");
            }

            return batteryDeploymentRecordMapper.getDeploymentRecordsByStatusChange(fromStatus, toStatus);
        } catch (Exception e) {
            log.error("根据状态变更获取部署记录失败, fromStatus: {}, toStatus: {}", fromStatus, toStatus, e);
            throw new RuntimeException("获取电池部署记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean recordBatteryDeployment(Long batteryId, String eventType, String fromStatus,
            String toStatus, String operatorType, Long operatorId, String notes) {
        try {
            log.info("记录电池部署事件, batteryId: {}, eventType: {}, fromStatus: {}, toStatus: {}",
                    batteryId, eventType, fromStatus, toStatus);

            // 参数验证
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            if (eventType == null || eventType.trim().isEmpty()) {
                throw new IllegalArgumentException("事件类型不能为空");
            }
            if (fromStatus == null || fromStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("原状态不能为空");
            }
            if (toStatus == null || toStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("目标状态不能为空");
            }
            if (operatorType == null || operatorType.trim().isEmpty()) {
                throw new IllegalArgumentException("操作者类型不能为空");
            }
            if (operatorId == null || operatorId <= 0) {
                throw new IllegalArgumentException("操作者ID不能为空或小于等于0");
            }

            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }

            BatteryDeploymentRecord record = new BatteryDeploymentRecord();
            record.setBatteryId(batteryId);
            record.setEventType(eventType);
            record.setFromStatus(fromStatus);
            record.setToStatus(toStatus);
            record.setEventTime(LocalDateTime.now());
            record.setOperatorType(operatorType);
            record.setOperatorId(operatorId);
            record.setNotes(notes != null ? notes : "");

            int result = batteryDeploymentRecordMapper.addDeploymentRecord(record);
            boolean success = result > 0;

            if (success) {
                log.info("电池部署事件记录成功, recordId: {}", record.getRecordId());
            } else {
                log.error("电池部署事件记录失败, batteryId: {}", batteryId);
            }

            return success;
        } catch (Exception e) {
            log.error("记录电池部署事件失败, batteryId: {}, eventType: {}", batteryId, eventType, e);
            throw new RuntimeException("记录电池部署事件失败: " + e.getMessage());
        }
    }

    /**
     * 验证部署记录参数
     */
    private void validateDeploymentRecord(BatteryDeploymentRecord deploymentRecord) {
        if (deploymentRecord == null) {
            throw new IllegalArgumentException("部署记录信息不能为空");
        }
        if (deploymentRecord.getBatteryId() == null || deploymentRecord.getBatteryId() <= 0) {
            throw new IllegalArgumentException("电池ID不能为空或小于等于0");
        }
        if (deploymentRecord.getEventType() == null || deploymentRecord.getEventType().trim().isEmpty()) {
            throw new IllegalArgumentException("事件类型不能为空");
        }
        if (deploymentRecord.getFromStatus() == null || deploymentRecord.getFromStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("原状态不能为空");
        }
        if (deploymentRecord.getToStatus() == null || deploymentRecord.getToStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("目标状态不能为空");
        }
        if (deploymentRecord.getOperatorType() == null || deploymentRecord.getOperatorType().trim().isEmpty()) {
            throw new IllegalArgumentException("操作者类型不能为空");
        }
        if (deploymentRecord.getOperatorId() == null || deploymentRecord.getOperatorId() <= 0) {
            throw new IllegalArgumentException("操作者ID不能为空或小于等于0");
        }
    }

    // 在类中添加分页查询方法实现
    @Override
    public List<BatteryDeploymentRecord> getDeploymentRecordsByPage(int pageNum, int pageSize, Long batteryId,
            String eventType, String operatorType) {
        try {
            log.info("分页查询部署记录, pageNum: {}, pageSize: {}, batteryId: {}, eventType: {}, operatorType: {}",
                    pageNum, pageSize, batteryId, eventType, operatorType);

            // 参数验证
            if (pageNum <= 0) {
                throw new IllegalArgumentException("页码必须大于0");
            }
            if (pageSize <= 0 || pageSize > 1000) {
                throw new IllegalArgumentException("每页大小必须在1-1000之间");
            }

            int offset = (pageNum - 1) * pageSize;
            return batteryDeploymentRecordMapper.getDeploymentRecordsByPage(offset, pageSize, batteryId, eventType,
                    operatorType);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("分页查询部署记录失败", e);
            throw new RuntimeException("分页查询部署记录失败: " + e.getMessage());
        }
    }

    // 添加统计方法
    @Override
    public int countDeploymentRecordsByCondition(Long batteryId, String eventType, String operatorType) {
        try {
            log.info("统计部署记录数量, batteryId: {}, eventType: {}, operatorType: {}", batteryId, eventType, operatorType);
            return batteryDeploymentRecordMapper.countDeploymentRecordsByCondition(batteryId, eventType, operatorType);
        } catch (Exception e) {
            log.error("统计部署记录数量失败", e);
            throw new RuntimeException("统计部署记录数量失败: " + e.getMessage());
        }
    }
}