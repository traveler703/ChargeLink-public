package com.chargelink.chargelink.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.BatteryStorageRecord;
import com.chargelink.chargelink.mapper.BatteryStorageRecordMapper;
import com.chargelink.chargelink.mapper.BatteryMapper;
import com.chargelink.chargelink.mapper.SlotMapper;
import com.chargelink.chargelink.service.BatteryStorageRecordService;

@Slf4j
@Service
public class BatteryStorageRecordServiceImpl implements BatteryStorageRecordService {

    @Autowired
    private BatteryStorageRecordMapper batteryStorageRecordMapper;

    @Autowired
    private BatteryMapper batteryMapper;

    @Autowired
    private SlotMapper slotMapper;

    @Override
    public List<BatteryStorageRecord> getAllStorageRecords() {
        try {
            log.info("获取所有电池存放记录");
            return batteryStorageRecordMapper.getAllStorageRecords();
        } catch (Exception e) {
            log.error("获取电池存放记录列表失败", e);
            throw new RuntimeException("获取电池存放记录列表失败: " + e.getMessage());
        }
    }

    @Override
    public BatteryStorageRecord getStorageRecordById(Long recordId) {
        try {
            log.info("根据ID获取电池存放记录, recordId: {}", recordId);
            if (recordId == null || recordId <= 0) {
                throw new IllegalArgumentException("记录ID不能为空或小于等于0");
            }

            BatteryStorageRecord record = batteryStorageRecordMapper.getStorageRecordById(recordId);
            if (record == null) {
                throw new RuntimeException("电池存放记录不存在，recordId: " + recordId);
            }
            return record;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取电池存放记录失败, recordId: {}", recordId, e);
            throw new RuntimeException("获取电池存放记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryStorageRecord> getStorageRecordsByBatteryId(Long batteryId) {
        try {
            log.info("根据电池ID获取存放记录, batteryId: {}", batteryId);
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }

            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }

            return batteryStorageRecordMapper.getStorageRecordsByBatteryId(batteryId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据电池ID获取存放记录失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("获取电池存放记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryStorageRecord> getStorageRecordsBySlotId(Long slotId) {
        try {
            log.info("根据槽位ID获取存放记录, slotId: {}", slotId);
            if (slotId == null || slotId <= 0) {
                throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
            }

            // 验证槽位是否存在
            if (slotMapper.getSlotById(slotId) == null) {
                throw new RuntimeException("槽位不存在，slotId: " + slotId);
            }

            return batteryStorageRecordMapper.getStorageRecordsBySlotId(slotId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据槽位ID获取存放记录失败, slotId: {}", slotId, e);
            throw new RuntimeException("获取电池存放记录失败: " + e.getMessage());
        }
    }

    @Override
    public BatteryStorageRecord getCurrentStorageRecordByBatteryId(Long batteryId) {
        try {
            log.info("获取电池当前存放记录, batteryId: {}", batteryId);
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }

            // 验证电池是否存在
            if (batteryMapper.getBatteryById(batteryId) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }

            BatteryStorageRecord record = batteryStorageRecordMapper.getCurrentStorageRecordByBatteryId(batteryId);
            if (record == null) {
                throw new RuntimeException("电池当前没有存放记录，batteryId: " + batteryId);
            }
            return record;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取电池当前存放记录失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("获取电池当前存放记录失败: " + e.getMessage());
        }
    }

    @Override
    public BatteryStorageRecord getCurrentStorageRecordBySlotId(Long slotId) {
        try {
            log.info("获取槽位当前存放记录, slotId: {}", slotId);
            if (slotId == null || slotId <= 0) {
                throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
            }

            // 验证槽位是否存在
            if (slotMapper.getSlotById(slotId) == null) {
                throw new RuntimeException("槽位不存在，slotId: " + slotId);
            }

            BatteryStorageRecord record = batteryStorageRecordMapper.getCurrentStorageRecordBySlotId(slotId);
            if (record == null) {
                throw new RuntimeException("槽位当前没有存放电池，slotId: " + slotId);
            }
            return record;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取槽位当前存放记录失败, slotId: {}", slotId, e);
            throw new RuntimeException("获取槽位当前存放记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryStorageRecord> getStorageRecordsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("根据时间范围获取存放记录, startTime: {}, endTime: {}", startTime, endTime);
            if (startTime == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endTime == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startTime.isAfter(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }

            return batteryStorageRecordMapper.getStorageRecordsByTimeRange(startTime, endTime);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据时间范围获取存放记录失败, startTime: {}, endTime: {}", startTime, endTime, e);
            throw new RuntimeException("获取电池存放记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryStorageRecord> getActiveStorageRecords() {
        try {
            log.info("获取所有活跃的存放记录");
            return batteryStorageRecordMapper.getActiveStorageRecords();
        } catch (Exception e) {
            log.error("获取活跃存放记录失败", e);
            throw new RuntimeException("获取活跃存放记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryStorageRecord> getStorageRecordsByCabinetId(Long cabinetId) {
        try {
            log.info("根据换电柜ID获取存放记录, cabinetId: {}", cabinetId);
            if (cabinetId == null || cabinetId <= 0) {
                throw new IllegalArgumentException("换电柜ID不能为空或小于等于0");
            }

            return batteryStorageRecordMapper.getStorageRecordsByCabinetId(cabinetId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据换电柜ID获取存放记录失败, cabinetId: {}", cabinetId, e);
            throw new RuntimeException("获取电池存放记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addStorageRecord(BatteryStorageRecord storageRecord) {
        try {
            log.info("添加电池存放记录, slotId: {}, batteryId: {}",
                    storageRecord.getSlotId(), storageRecord.getBatteryId());

            // 参数验证
            validateStorageRecord(storageRecord);

            // 验证电池是否存在
            if (batteryMapper.getBatteryById(storageRecord.getBatteryId()) == null) {
                throw new RuntimeException("电池不存在，batteryId: " + storageRecord.getBatteryId());
            }

            // 验证槽位是否存在
            if (slotMapper.getSlotById(storageRecord.getSlotId()) == null) {
                throw new RuntimeException("槽位不存在，slotId: " + storageRecord.getSlotId());
            }

            // 检查槽位是否已被占用
            BatteryStorageRecord existingRecord = batteryStorageRecordMapper
                    .getCurrentStorageRecordBySlotId(storageRecord.getSlotId());
            if (existingRecord != null) {
                throw new RuntimeException("槽位已被占用，slotId: " + storageRecord.getSlotId());
            }

            // 检查电池是否已在其他槽位
            BatteryStorageRecord batteryRecord = batteryStorageRecordMapper
                    .getCurrentStorageRecordByBatteryId(storageRecord.getBatteryId());
            if (batteryRecord != null) {
                throw new RuntimeException("电池已在其他槽位存放，batteryId: " + storageRecord.getBatteryId());
            }

            // 设置默认存放时间
            if (storageRecord.getStoredTime() == null) {
                storageRecord.setStoredTime(LocalDateTime.now());
            }

            int result = batteryStorageRecordMapper.addStorageRecord(storageRecord);
            log.info("电池存放记录添加成功, recordId: {}", storageRecord.getRecordId());
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("存放记录参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加电池存放记录失败: {}", storageRecord, e);
            throw new RuntimeException("添加电池存放记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int completeStorageRecord(Long recordId, LocalDateTime removedTime) {
        try {
            log.info("完成电池存放记录, recordId: {}, removedTime: {}", recordId, removedTime);

            if (recordId == null || recordId <= 0) {
                throw new IllegalArgumentException("记录ID不能为空或小于等于0");
            }
            if (removedTime == null) {
                removedTime = LocalDateTime.now();
            }

            // 验证记录是否存在且未完成
            BatteryStorageRecord existing = batteryStorageRecordMapper.getStorageRecordById(recordId);
            if (existing == null) {
                throw new RuntimeException("电池存放记录不存在，recordId: " + recordId);
            }
            if (existing.getRemovedTime() != null) {
                throw new RuntimeException("电池存放记录已完成，recordId: " + recordId);
            }

            int result = batteryStorageRecordMapper.completeStorageRecord(recordId, removedTime);
            log.info("电池存放记录完成成功, recordId: {}", recordId);
            return result;
        } catch (Exception e) {
            log.error("完成电池存放记录失败, recordId: {}", recordId, e);
            throw new RuntimeException("完成电池存放记录失败: " + e.getMessage());
        }
    }

    @Override
    public int countActiveStorageRecordsByBatteryId(Long batteryId) {
        try {
            log.info("统计电池活跃存放记录数量, batteryId: {}", batteryId);

            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }

            return batteryStorageRecordMapper.countActiveStorageRecordsByBatteryId(batteryId);
        } catch (Exception e) {
            log.error("统计电池活跃存放记录数量失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("统计电池活跃存放记录数量失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatteryStorageRecord> getStorageRecordsWithDuration(Long minDuration, Long maxDuration) {
        try {
            log.info("根据存放时长获取存放记录, minDuration: {}, maxDuration: {}", minDuration, maxDuration);

            if (minDuration != null && minDuration < 0) {
                throw new IllegalArgumentException("最小时长不能为负数");
            }
            if (maxDuration != null && maxDuration < 0) {
                throw new IllegalArgumentException("最大时长不能为负数");
            }
            if (minDuration != null && maxDuration != null && minDuration > maxDuration) {
                throw new IllegalArgumentException("最小时长不能大于最大时长");
            }

            return batteryStorageRecordMapper.getStorageRecordsWithDuration(minDuration, maxDuration);
        } catch (Exception e) {
            log.error("根据存放时长获取存放记录失败", e);
            throw new RuntimeException("获取电池存放记录失败: " + e.getMessage());
        }
    }

    /**
     * 验证存放记录参数
     */
    private void validateStorageRecord(BatteryStorageRecord storageRecord) {
        if (storageRecord == null) {
            throw new IllegalArgumentException("存放记录信息不能为空");
        }
        if (storageRecord.getSlotId() == null || storageRecord.getSlotId() <= 0) {
            throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
        }
        if (storageRecord.getBatteryId() == null || storageRecord.getBatteryId() <= 0) {
            throw new IllegalArgumentException("电池ID不能为空或小于等于0");
        }
    }

    @Override
    public Map<String, Object> getStorageRecordsByPage(Integer pageNum, Integer pageSize,
            Long batteryId, Long slotId,
            Long cabinetId, String status) {
        try {
            log.info("分页查询电池存放记录, pageNum: {}, pageSize: {}, batteryId: {}, slotId: {}, status: {}",
                    pageNum, pageSize, batteryId, slotId, status);

            // 参数验证和默认值设置
            if (pageNum == null || pageNum <= 0) {
                pageNum = 1;
            }
            if (pageSize == null || pageSize <= 0) {
                pageSize = 10;
            }
            if (pageSize > 100) {
                pageSize = 100; // 限制最大页大小
            }

            // 计算偏移量
            int offset = (pageNum - 1) * pageSize;

            // 查询数据
            List<BatteryStorageRecord> records = batteryStorageRecordMapper.getStorageRecordsByPage(
                    offset, pageSize, batteryId, slotId, status);

            // 查询总数
            int total = batteryStorageRecordMapper.countStorageRecordsByCondition(
                    batteryId, slotId, status);

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", records);
            result.put("total", total);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            result.put("pages", (int) Math.ceil((double) total / pageSize));

            log.info("分页查询成功, 总数: {}, 当前页: {}, 页大小: {}", total, pageNum, pageSize);
            return result;
        } catch (Exception e) {
            log.error("分页查询电池存放记录失败", e);
            throw new RuntimeException("分页查询电池存放记录失败: " + e.getMessage());
        }
    }
}