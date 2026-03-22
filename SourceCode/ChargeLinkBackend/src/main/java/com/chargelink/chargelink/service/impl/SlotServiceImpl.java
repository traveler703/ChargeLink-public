package com.chargelink.chargelink.service.impl;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.Slot;
import com.chargelink.chargelink.domain.BatteryStorageRecord;
import com.chargelink.chargelink.mapper.SlotMapper;
import com.chargelink.chargelink.mapper.BatterySwapCabinetMapper;
import com.chargelink.chargelink.mapper.BatteryStorageRecordMapper;
import com.chargelink.chargelink.service.SlotService;

@Slf4j
@Service
public class SlotServiceImpl implements SlotService {
    
    @Autowired
    private SlotMapper slotMapper;
    
    @Autowired
    private BatterySwapCabinetMapper batterySwapCabinetMapper;
    
    @Autowired
    private BatteryStorageRecordMapper batteryStorageRecordMapper;

    @Override
    public List<Slot> getAllSlots() {
        try {
            log.info("获取所有槽位信息");
            return slotMapper.getAllSlots();
        } catch (Exception e) {
            log.error("获取槽位列表失败", e);
            throw new RuntimeException("获取槽位列表失败: " + e.getMessage());
        }
    }

    @Override
    public Slot getSlotById(Long slotId) {
        try {
            log.info("根据ID获取槽位信息, slotId: {}", slotId);
            if (slotId == null || slotId <= 0) {
                throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
            }
            
            Slot slot = slotMapper.getSlotById(slotId);
            if (slot == null) {
                throw new RuntimeException("槽位不存在，slotId: " + slotId);
            }
            return slot;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取槽位信息失败, slotId: {}", slotId, e);
            throw new RuntimeException("获取槽位信息失败: " + e.getMessage());
        }
    }

    @Override
    public List<Slot> getSlotsByCabinetId(Long cabinetId) {
        try {
            log.info("根据换电柜ID获取槽位, cabinetId: {}", cabinetId);
            if (cabinetId == null || cabinetId <= 0) {
                throw new IllegalArgumentException("换电柜ID不能为空或小于等于0");
            }
            
            // 验证换电柜是否存在
            if (batterySwapCabinetMapper.getBatterySwapCabinetById(cabinetId) == null) {
                throw new RuntimeException("换电柜不存在，cabinetId: " + cabinetId);
            }
            
            return slotMapper.getSlotsByCabinetId(cabinetId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据换电柜ID获取槽位失败, cabinetId: {}", cabinetId, e);
            throw new RuntimeException("获取槽位列表失败: " + e.getMessage());
        }
    }

    @Override
    public Slot getSlotByCabinetIdAndNumber(Long cabinetId, Integer slotNumber) {
        try {
            log.info("根据换电柜ID和槽位编号获取槽位, cabinetId: {}, slotNumber: {}", cabinetId, slotNumber);
            if (cabinetId == null || cabinetId <= 0) {
                throw new IllegalArgumentException("换电柜ID不能为空或小于等于0");
            }
            if (slotNumber == null || slotNumber <= 0) {
                throw new IllegalArgumentException("槽位编号不能为空或小于等于0");
            }
            
            Slot slot = slotMapper.getSlotByCabinetIdAndNumber(cabinetId, slotNumber);
            if (slot == null) {
                throw new RuntimeException("槽位不存在，cabinetId: " + cabinetId + ", slotNumber: " + slotNumber);
            }
            return slot;
        } catch (Exception e) {
            log.error("根据换电柜ID和槽位编号获取槽位失败, cabinetId: {}, slotNumber: {}", cabinetId, slotNumber, e);
            throw new RuntimeException("获取槽位信息失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addSlot(Slot slot) {
        try {
            log.info("添加新槽位, cabinetId: {}, slotNumber: {}", slot.getCabinetId(), slot.getSlotNumber());
            log.debug("槽位详细信息: {}", slot);
            
            // 参数验证
            validateSlot(slot);
            
            // 验证换电柜是否存在
            log.debug("开始验证换电柜是否存在, cabinetId: {}", slot.getCabinetId());
            try {
                if (batterySwapCabinetMapper.getBatterySwapCabinetById(slot.getCabinetId()) == null) {
                    String errorMsg = "换电柜不存在，cabinetId: " + slot.getCabinetId();
                    log.warn(errorMsg);
                    throw new RuntimeException(errorMsg);
                }
                log.debug("换电柜验证通过");
            } catch (Exception e) {
                log.error("验证换电柜时发生异常, cabinetId: {}", slot.getCabinetId(), e);
                throw new RuntimeException("验证换电柜失败: " + e.getMessage(), e);
            }
            
            // 添加槽位（不再验证槽位编号是否重复）
            log.debug("开始插入槽位数据");
            int result = slotMapper.addSlot(slot);
            log.info("槽位添加成功, slotId: {}, 影响行数: {}", slot.getSlotId(), result);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("槽位参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.error("业务验证失败: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("添加槽位失败, 槽位信息: {}", slot, e);
            String errorMsg = e.getMessage() != null ? e.getMessage() : "数据库操作失败";
            throw new RuntimeException("添加槽位失败: " + errorMsg, e);
        }
    }

    @Override
    @Transactional
    public int updateSlot(Slot slot) {
        try {
            log.info("更新槽位信息, slotId: {}", slot.getSlotId());
            
            // 参数验证
            validateSlot(slot);
            
            // 验证槽位是否存在
            Slot existing = slotMapper.getSlotById(slot.getSlotId());
            if (existing == null) {
                throw new RuntimeException("槽位不存在，slotId: " + slot.getSlotId());
            }
            
            // 验证换电柜是否存在
            if (batterySwapCabinetMapper.getBatterySwapCabinetById(slot.getCabinetId()) == null) {
                throw new RuntimeException("换电柜不存在，cabinetId: " + slot.getCabinetId());
            }
            
            // 不再验证槽位编号是否重复
            
            int result = slotMapper.updateSlot(slot);
            log.info("槽位更新成功, slotId: {}", slot.getSlotId());
            return result;
        } catch (IllegalArgumentException e) {
            log.error("参数验证失败, slotId: {}", slot.getSlotId(), e);
            throw e;
        } catch (RuntimeException e) {
            log.error("业务验证失败, slotId: {}", slot.getSlotId(), e);
            throw e;
        } catch (Exception e) {
            log.error("更新槽位失败, slotId: {}", slot.getSlotId(), e);
            String errorMsg = e.getMessage() != null ? e.getMessage() : "数据库操作失败";
            throw new RuntimeException("更新槽位失败: " + errorMsg, e);
        }
    }

    @Override
    @Transactional
    public int deleteSlot(Long slotId) {
        try {
            log.info("删除槽位, slotId: {}", slotId);
            
            if (slotId == null || slotId <= 0) {
                throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
            }
            
            // 验证槽位是否存在
            Slot existing = slotMapper.getSlotById(slotId);
            if (existing == null) {
                throw new RuntimeException("槽位不存在，slotId: " + slotId);
            }
            
            // 检查槽位是否正在使用
            if ("occupied".equals(existing.getSlotStatus()) || "in_use".equals(existing.getSlotStatus())) {
                throw new RuntimeException("槽位正在使用中，无法删除");
            }
            
            int result = slotMapper.deleteSlot(slotId);
            log.info("槽位删除成功, slotId: {}", slotId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除槽位失败, slotId: {}", slotId, e);
            throw new RuntimeException("删除槽位失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteSlotsByCabinetId(Long cabinetId) {
        try {
            log.info("删除换电柜的所有槽位, cabinetId: {}", cabinetId);
            
            if (cabinetId == null || cabinetId <= 0) {
                throw new IllegalArgumentException("换电柜ID不能为空或小于等于0");
            }
            
            // 验证换电柜是否存在
            if (batterySwapCabinetMapper.getBatterySwapCabinetById(cabinetId) == null) {
                throw new RuntimeException("换电柜不存在，cabinetId: " + cabinetId);
            }
            
            int result = slotMapper.deleteSlotsByCabinetId(cabinetId);
            log.info("换电柜槽位删除成功, cabinetId: {}, 删除数量: {}", cabinetId, result);
            return result;
        } catch (Exception e) {
            log.error("删除换电柜槽位失败, cabinetId: {}", cabinetId, e);
            throw new RuntimeException("删除槽位失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateSlotStatus(Long slotId, String slotStatus) {
        try {
            log.info("更新槽位状态, slotId: {}, slotStatus: {}", slotId, slotStatus);
            
            if (slotId == null || slotId <= 0) {
                throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
            }
            if (slotStatus == null || slotStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("槽位状态不能为空");
            }
            
            // 验证槽位是否存在
            Slot existing = slotMapper.getSlotById(slotId);
            if (existing == null) {
                throw new RuntimeException("槽位不存在，slotId: " + slotId);
            }
            
            int result = slotMapper.updateSlotStatus(slotId, slotStatus);
            log.info("槽位状态更新成功, slotId: {}, slotStatus: {}", slotId, slotStatus);
            return result;
        } catch (Exception e) {
            log.error("更新槽位状态失败, slotId: {}, slotStatus: {}", slotId, slotStatus, e);
            throw new RuntimeException("更新槽位状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateDoorLockStatus(Long slotId, String doorLockStatus) {
        try {
            log.info("更新槽位门锁状态, slotId: {}, doorLockStatus: {}", slotId, doorLockStatus);
            
            if (slotId == null || slotId <= 0) {
                throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
            }
            if (doorLockStatus == null || doorLockStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("门锁状态不能为空");
            }
            
            // 验证槽位是否存在
            Slot existing = slotMapper.getSlotById(slotId);
            if (existing == null) {
                throw new RuntimeException("槽位不存在，slotId: " + slotId);
            }
            
            int result = slotMapper.updateDoorLockStatus(slotId, doorLockStatus);
            log.info("槽位门锁状态更新成功, slotId: {}, doorLockStatus: {}", slotId, doorLockStatus);
            return result;
        } catch (Exception e) {
            log.error("更新槽位门锁状态失败, slotId: {}, doorLockStatus: {}", slotId, doorLockStatus, e);
            throw new RuntimeException("更新门锁状态失败: " + e.getMessage());
        }
    }

    @Override
    public int countAvailableSlotsByCabinetId(Long cabinetId) {
        try {
            log.info("统计换电柜可用槽位数量, cabinetId: {}", cabinetId);
            
            if (cabinetId == null || cabinetId <= 0) {
                throw new IllegalArgumentException("换电柜ID不能为空或小于等于0");
            }
            
            return slotMapper.countSlotsByCabinetIdAndStatus(cabinetId, "available");
        } catch (Exception e) {
            log.error("统计可用槽位失败, cabinetId: {}", cabinetId, e);
            throw new RuntimeException("统计可用槽位失败: " + e.getMessage());
        }
    }

    /**
     * 验证槽位参数
     */
    private void validateSlot(Slot slot) {
        if (slot == null) {
            throw new IllegalArgumentException("槽位信息不能为空");
        }
        if (slot.getCabinetId() == null || slot.getCabinetId() <= 0) {
            throw new IllegalArgumentException("换电柜ID不能为空或小于等于0");
        }
        if (slot.getSlotNumber() == null || slot.getSlotNumber() <= 0) {
            throw new IllegalArgumentException("槽位编号不能为空或小于等于0");
        }
        if (slot.getSlotType() == null || slot.getSlotType().trim().isEmpty()) {
            throw new IllegalArgumentException("槽位类型不能为空");
        }
        if (slot.getSlotStatus() == null || slot.getSlotStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("槽位状态不能为空");
        }
        if (slot.getDoorLockStatus() == null || slot.getDoorLockStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("门锁状态不能为空");
        }
    }

    @Override
    public Long getBatteryIdBySlotId(Long slotId) {
        try {
            log.info("查询槽位当前存放的电池ID, slotId: {}", slotId);
            if (slotId == null || slotId <= 0) {
                throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
            }
            
            // 查询槽位最新的存储记录
            BatteryStorageRecord record = batteryStorageRecordMapper.getCurrentStorageRecordBySlotId(slotId);
            
            // 如果没有记录或记录的removedTime不为null，说明没有电池
            if (record == null || record.getRemovedTime() != null) {
                log.info("槽位没有电池, slotId: {}", slotId);
                return -1L;
            }
            
            // 返回当前存放的电池ID
            log.info("槽位当前存放的电池ID: {}", record.getBatteryId());
            return record.getBatteryId();
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("查询槽位电池ID失败, slotId: {}", slotId, e);
            throw new RuntimeException("查询槽位电池ID失败: " + e.getMessage());
        }
    }
}