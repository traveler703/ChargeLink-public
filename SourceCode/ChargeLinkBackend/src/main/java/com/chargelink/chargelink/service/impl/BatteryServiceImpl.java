package com.chargelink.chargelink.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.Battery;
import com.chargelink.chargelink.domain.BatteryStorageRecord;
import com.chargelink.chargelink.domain.SwapOrder;
import com.chargelink.chargelink.domain.Subscription;
import com.chargelink.chargelink.domain.Payment;
import com.chargelink.chargelink.domain.PriceStrategy;
import com.chargelink.chargelink.domain.Slot;
import com.chargelink.chargelink.mapper.BatteryMapper;
import com.chargelink.chargelink.mapper.BatteryStorageRecordMapper;
import com.chargelink.chargelink.mapper.SlotMapper;
import com.chargelink.chargelink.mapper.SwapOrderMapper;
import com.chargelink.chargelink.mapper.SubscriptionMapper;
import com.chargelink.chargelink.mapper.PriceStrategyMapper;
import com.chargelink.chargelink.mapper.PaymentMapper;
import com.chargelink.chargelink.service.BatteryService;
import com.chargelink.chargelink.service.BatteryDeploymentRecordService;
import com.chargelink.chargelink.service.BatteryStorageRecordService;
import com.chargelink.chargelink.service.UserService;

@Slf4j
@Service
public class BatteryServiceImpl implements BatteryService {
    
    @Autowired
    private BatteryMapper batteryMapper;
    
    @Autowired
    private BatteryDeploymentRecordService batteryDeploymentRecordService;
    
    @Autowired
    private BatteryStorageRecordService batteryStorageRecordService;
    
    @Autowired
    private BatteryStorageRecordMapper batteryStorageRecordMapper;
    
    @Autowired
    private SlotMapper slotMapper;
    
    @Autowired
    private SwapOrderMapper swapOrderMapper;
    
    @Autowired
    private SubscriptionMapper subscriptionMapper;
    
    @Autowired
    private PriceStrategyMapper priceStrategyMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private UserService userService;

    // 默认退役阈值
    private static final BigDecimal DEFAULT_RETIRE_THRESHOLD = new BigDecimal("60.0");
    // 默认维护阈值
    private static final BigDecimal DEFAULT_MAINTENANCE_THRESHOLD = new BigDecimal("80.0");

    @Override
    public List<Battery> getAllBatteries() {
        try {
            log.info("获取所有电池信息");
            return batteryMapper.getAllBatteries();
        } catch (Exception e) {
            log.error("获取电池列表失败", e);
            throw new RuntimeException("获取电池列表失败: " + e.getMessage());
        }
    }

    @Override
    public Battery getBatteryById(Long batteryId) {
        try {
            log.info("根据ID获取电池信息, batteryId: {}", batteryId);
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            
            Battery battery = batteryMapper.getBatteryById(batteryId);
            if (battery == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            return battery;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取电池信息失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("获取电池信息失败: " + e.getMessage());
        }
    }

    @Override
    public List<Battery> getBatteriesByStatus(String status) {
        try {
            log.info("根据状态获取电池, status: {}", status);
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("电池状态不能为空");
            }
            
            return batteryMapper.getBatteriesByStatus(status);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据状态获取电池失败, status: {}", status, e);
            throw new RuntimeException("获取电池列表失败: " + e.getMessage());
        }
    }

    @Override
    public List<Battery> getBatteriesByType(String batteryType) {
        try {
            log.info("根据类型获取电池, batteryType: {}", batteryType);
            if (batteryType == null || batteryType.trim().isEmpty()) {
                throw new IllegalArgumentException("电池类型不能为空");
            }
            
            return batteryMapper.getBatteriesByType(batteryType);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据类型获取电池失败, batteryType: {}", batteryType, e);
            throw new RuntimeException("获取电池列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addBattery(Battery battery) {
        try {
            log.info("添加新电池, batteryType: {}", battery.getBatteryType());
            
            // 参数验证
            validateBattery(battery);
            
            // 设置默认值
            if (battery.getCurrentHealthPercentage() == null) {
                battery.setCurrentHealthPercentage(new BigDecimal("100.0"));
            }
            if (battery.getTotalCycles() == null) {
                battery.setTotalCycles(0);
            }
            if (battery.getStatus() == null) {
                battery.setStatus("in_stock");
            }
            
            // 验证健康度范围
            if (battery.getCurrentHealthPercentage().compareTo(BigDecimal.ZERO) < 0 || 
                battery.getCurrentHealthPercentage().compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("电池健康度必须在0-100之间");
            }
            
            int result = batteryMapper.addBattery(battery);
            log.info("电池添加成功, batteryId: {}", battery.getBatteryId());
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("电池参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加电池失败: {}", battery, e);
            throw new RuntimeException("添加电池失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addBatteryWithManager(Battery battery, Long managerId) {
        try {
            log.info("添加新电池（带管理员）, batteryType: {}, managerId: {}", battery.getBatteryType(), managerId);
            
            // 验证管理员ID
            if (managerId == null || managerId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            
            // 参数验证
            validateBattery(battery);
            
            // 设置默认值
            if (battery.getCurrentHealthPercentage() == null) {
                battery.setCurrentHealthPercentage(new BigDecimal("100.0"));
            }
            if (battery.getTotalCycles() == null) {
                battery.setTotalCycles(0);
            }
            if (battery.getStatus() == null) {
                battery.setStatus("in_stock");
            }
            
            // 验证健康度范围
            if (battery.getCurrentHealthPercentage().compareTo(BigDecimal.ZERO) < 0 || 
                battery.getCurrentHealthPercentage().compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("电池健康度必须在0-100之间");
            }
            
            // 添加电池
            int result = batteryMapper.addBattery(battery);
            
            if (result > 0 && battery.getBatteryId() != null) {
                log.info("电池添加成功, batteryId: {}", battery.getBatteryId());
                
                // 同步创建电池部署记录（入库记录）
                try {
                    boolean recordResult = batteryDeploymentRecordService.recordBatteryDeployment(
                        battery.getBatteryId(),      // battery_id
                        "stockin",                   // event_type
                        "not_in_stock",              // from_status
                        "in_stock",                  // to_status
                        "manager",                   // operator_type
                        managerId,                   // operator_id
                        "电池入库"                    // notes
                    );
                    
                    if (recordResult) {
                        log.info("电池入库记录创建成功, batteryId: {}, managerId: {}", battery.getBatteryId(), managerId);
                    } else {
                        log.warn("电池入库记录创建失败, batteryId: {}, managerId: {}", battery.getBatteryId(), managerId);
                        // 记录创建失败不影响电池添加的成功，只记录警告
                    }
                } catch (Exception e) {
                    log.error("创建电池入库记录失败, batteryId: {}, managerId: {}", battery.getBatteryId(), managerId, e);
                    // 记录创建失败不影响电池添加的成功，只记录错误
                }
            }
            
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("电池参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加电池失败: {}", battery, e);
            throw new RuntimeException("添加电池失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateBattery(Battery battery) {
        try {
            log.info("更新电池信息, batteryId: {}", battery.getBatteryId());
            
            // 参数验证
            validateBattery(battery);
            
            // 验证电池是否存在
            Battery existing = batteryMapper.getBatteryById(battery.getBatteryId());
            if (existing == null) {
                throw new RuntimeException("电池不存在，batteryId: " + battery.getBatteryId());
            }
            
            // 验证健康度范围
            if (battery.getCurrentHealthPercentage().compareTo(BigDecimal.ZERO) < 0 || 
                battery.getCurrentHealthPercentage().compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("电池健康度必须在0-100之间");
            }
            
            int result = batteryMapper.updateBattery(battery);
            log.info("电池更新成功, batteryId: {}", battery.getBatteryId());
            return result;
        } catch (Exception e) {
            log.error("更新电池失败, batteryId: {}", battery.getBatteryId(), e);
            throw new RuntimeException("更新电池失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteBattery(Long batteryId) {
        try {
            log.info("删除电池, batteryId: {}", batteryId);
            
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            
            // 验证电池是否存在
            Battery existing = batteryMapper.getBatteryById(batteryId);
            if (existing == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            // 检查电池是否正在使用
            if ("in_use".equals(existing.getStatus()) || "charging".equals(existing.getStatus())) {
                throw new RuntimeException("电池正在使用中，无法删除");
            }
            
            int result = batteryMapper.deleteBattery(batteryId);
            log.info("电池删除成功, batteryId: {}", batteryId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除电池失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("删除电池失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateBatteryStatus(Long batteryId, String status) {
        try {
            log.info("更新电池状态, batteryId: {}, status: {}", batteryId, status);
            
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("电池状态不能为空");
            }
            
            // 验证电池是否存在
            Battery existing = batteryMapper.getBatteryById(batteryId);
            if (existing == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            int result = batteryMapper.updateBatteryStatus(batteryId, status);
            log.info("电池状态更新成功, batteryId: {}, status: {}", batteryId, status);
            return result;
        } catch (Exception e) {
            log.error("更新电池状态失败, batteryId: {}, status: {}", batteryId, status, e);
            throw new RuntimeException("更新电池状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateBatteryHealth(Long batteryId, BigDecimal healthPercentage) {
        try {
            log.info("更新电池健康度, batteryId: {}, healthPercentage: {}", batteryId, healthPercentage);
            
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            if (healthPercentage == null) {
                throw new IllegalArgumentException("健康度不能为空");
            }
            if (healthPercentage.compareTo(BigDecimal.ZERO) < 0 || healthPercentage.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("电池健康度必须在0-100之间");
            }
            
            // 验证电池是否存在
            Battery existing = batteryMapper.getBatteryById(batteryId);
            if (existing == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            int result = batteryMapper.updateBatteryHealth(batteryId, healthPercentage);
            
            // 如果健康度低于退役阈值，自动退役
            if (healthPercentage.compareTo(DEFAULT_RETIRE_THRESHOLD) < 0) {
                batteryMapper.updateBatteryStatus(batteryId, "retired");
                log.warn("电池健康度过低，已自动退役, batteryId: {}, healthPercentage: {}", batteryId, healthPercentage);
            }
            
            log.info("电池健康度更新成功, batteryId: {}, healthPercentage: {}", batteryId, healthPercentage);
            return result;
        } catch (Exception e) {
            log.error("更新电池健康度失败, batteryId: {}, healthPercentage: {}", batteryId, healthPercentage, e);
            throw new RuntimeException("更新电池健康度失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int incrementCycleCount(Long batteryId) {
        try {
            log.info("增加电池循环次数, batteryId: {}", batteryId);
            
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            
            // 验证电池是否存在
            Battery existing = batteryMapper.getBatteryById(batteryId);
            if (existing == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            int result = batteryMapper.incrementCycleCount(batteryId);
            log.info("电池循环次数增加成功, batteryId: {}", batteryId);
            return result;
        } catch (Exception e) {
            log.error("增加电池循环次数失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("增加循环次数失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateLastMaintenanceDate(Long batteryId) {
        try {
            log.info("更新电池最后维护时间, batteryId: {}", batteryId);
            
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            
            // 验证电池是否存在
            Battery existing = batteryMapper.getBatteryById(batteryId);
            if (existing == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            int result = batteryMapper.updateLastMaintenanceDate(batteryId, LocalDateTime.now());
            log.info("电池最后维护时间更新成功, batteryId: {}", batteryId);
            return result;
        } catch (Exception e) {
            log.error("更新电池最后维护时间失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("更新维护时间失败: " + e.getMessage());
        }
    }

    @Override
    public List<Battery> getBatteriesNeedMaintenance(BigDecimal healthThreshold) {
        try {
            log.info("获取需要维护的电池列表, healthThreshold: {}", healthThreshold);
            
            BigDecimal threshold = healthThreshold != null ? healthThreshold : DEFAULT_MAINTENANCE_THRESHOLD;
            
            if (threshold.compareTo(BigDecimal.ZERO) < 0 || threshold.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("健康度阈值必须在0-100之间");
            }
            
            return batteryMapper.getBatteriesNeedMaintenance(threshold);
        } catch (Exception e) {
            log.error("获取需要维护的电池列表失败", e);
            throw new RuntimeException("获取需要维护的电池列表失败: " + e.getMessage());
        }
    }

    @Override
    public int countBatteriesByStatus(String status) {
        try {
            log.info("统计电池数量, status: {}", status);
            
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("电池状态不能为空");
            }
            
            return batteryMapper.countBatteriesByStatus(status);
        } catch (Exception e) {
            log.error("统计电池数量失败, status: {}", status, e);
            throw new RuntimeException("统计电池数量失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean retireBatteryIfUnhealthy(Long batteryId, BigDecimal retireThreshold) {
        try {
            log.info("检查并退役不健康电池, batteryId: {}, retireThreshold: {}", batteryId, retireThreshold);
            
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            
            BigDecimal threshold = retireThreshold != null ? retireThreshold : DEFAULT_RETIRE_THRESHOLD;
            
            // 验证电池是否存在
            Battery battery = batteryMapper.getBatteryById(batteryId);
            if (battery == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            // 如果健康度低于阈值，则退役
            if (battery.getCurrentHealthPercentage().compareTo(threshold) < 0) {
                batteryMapper.updateBatteryStatus(batteryId, "retired");
                log.warn("电池健康度过低，已自动退役, batteryId: {}, healthPercentage: {}", batteryId, battery.getCurrentHealthPercentage());
                return true;
            }
            
            return false;
        } catch (Exception e) {
            log.error("检查并退役电池失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("检查并退役电池失败: " + e.getMessage());
        }
    }

    /**
     * 验证电池参数
     */
    private void validateBattery(Battery battery) {
        if (battery == null) {
            throw new IllegalArgumentException("电池信息不能为空");
        }
        if (battery.getBatteryType() == null || battery.getBatteryType().trim().isEmpty()) {
            throw new IllegalArgumentException("电池类型不能为空");
        }
        if (battery.getManufactureDate() == null) {
            throw new IllegalArgumentException("生产日期不能为空");
        }
        if (battery.getPurchaseDate() == null) {
            throw new IllegalArgumentException("采购日期不能为空");
        }
        if (battery.getInitialCapacity() == null || battery.getInitialCapacity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("初始容量必须大于0");
        }
        if (battery.getCurrentHealthPercentage() == null) {
            throw new IllegalArgumentException("当前健康度百分比不能为空");
        }
        // 验证采购日期不能早于生产日期
        if (battery.getPurchaseDate().isBefore(battery.getManufactureDate())) {
            throw new IllegalArgumentException("采购日期不能早于生产日期");
        }
    }

    @Override
    @Transactional
    public boolean stockoutBatteryToCabinet(Long batteryId, Long slotId, Long operationStaffId) {
        try {
            log.info("电池出库入柜, batteryId: {}, slotId: {}, operationStaffId: {}", batteryId, slotId, operationStaffId);
            
            // 参数验证
            if (batteryId == null || batteryId <= 0) {
                throw new IllegalArgumentException("电池ID不能为空或小于等于0");
            }
            if (slotId == null || slotId <= 0) {
                throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
            }
            if (operationStaffId == null || operationStaffId <= 0) {
                throw new IllegalArgumentException("操作人员ID不能为空或小于等于0");
            }
            
            // 验证电池是否存在
            Battery battery = batteryMapper.getBatteryById(batteryId);
            if (battery == null) {
                throw new RuntimeException("电池不存在，batteryId: " + batteryId);
            }
            
            // 验证电池状态是否为 in_stock
            if (!"in_stock".equals(battery.getStatus())) {
                throw new RuntimeException("电池状态不是 in_stock，无法出库入柜。当前状态: " + battery.getStatus());
            }
            
            // 验证槽位是否存在
            if (slotMapper.getSlotById(slotId) == null) {
                throw new RuntimeException("槽位不存在，slotId: " + slotId);
            }
            
            // 验证槽位是否已被占用（直接使用 mapper，避免 service 层的异常）
            BatteryStorageRecord existingSlotRecord = batteryStorageRecordMapper.getCurrentStorageRecordBySlotId(slotId);
            if (existingSlotRecord != null) {
                throw new RuntimeException("槽位已被占用，slotId: " + slotId);
            }
            
            // 验证电池是否已在其他槽位（直接使用 mapper，避免 service 层的异常）
            BatteryStorageRecord existingBatteryRecord = batteryStorageRecordMapper.getCurrentStorageRecordByBatteryId(batteryId);
            if (existingBatteryRecord != null) {
                throw new RuntimeException("电池已在其他槽位存放，batteryId: " + batteryId);
            }
            
            // ① 修改电池状态为 in_cabinet
            int statusUpdateResult = batteryMapper.updateBatteryStatus(batteryId, "in_cabinet");
            if (statusUpdateResult <= 0) {
                throw new RuntimeException("更新电池状态失败，batteryId: " + batteryId);
            }
            log.info("电池状态更新成功, batteryId: {}, status: in_cabinet", batteryId);
            
            // ② 创建电池部署记录
            try {
                boolean deploymentRecordResult = batteryDeploymentRecordService.recordBatteryDeployment(
                    batteryId,                    // battery_id
                    "withdraw",                    // event_type（出库）
                    "in_stock",                   // from_status
                    "in_cabinet",                 // to_status
                    "operator",                   // operator_type
                    operationStaffId,             // operator_id
                    "电池出库入柜"                  // notes
                );
                
                if (deploymentRecordResult) {
                    log.info("电池部署记录创建成功, batteryId: {}, operationStaffId: {}", batteryId, operationStaffId);
                } else {
                    log.warn("电池部署记录创建失败, batteryId: {}, operationStaffId: {}", batteryId, operationStaffId);
                    // 记录创建失败不影响整个流程，只记录警告
                }
            } catch (Exception e) {
                log.error("创建电池部署记录失败, batteryId: {}, operationStaffId: {}", batteryId, operationStaffId, e);
                // 记录创建失败不影响整个流程，只记录错误
            }
            
            // ③ 创建电池存储记录
            try {
                BatteryStorageRecord storageRecord = new BatteryStorageRecord();
                storageRecord.setSlotId(slotId);
                storageRecord.setBatteryId(batteryId);
                storageRecord.setStoredTime(LocalDateTime.now());
                
                int storageRecordResult = batteryStorageRecordService.addStorageRecord(storageRecord);
                
                if (storageRecordResult > 0) {
                    log.info("电池存储记录创建成功, batteryId: {}, slotId: {}", batteryId, slotId);
                    
                    // ④ 更新槽位状态为已占用
                    int slotStatusUpdateResult = slotMapper.updateSlotStatus(slotId, "occupied");
                    if (slotStatusUpdateResult > 0) {
                        log.info("槽位状态更新成功, slotId: {}, status: occupied", slotId);
                    } else {
                        log.warn("槽位状态更新失败, slotId: {}", slotId);
                        // 状态更新失败不影响主流程，只记录警告
                    }
                } else {
                    log.warn("电池存储记录创建失败, batteryId: {}, slotId: {}", batteryId, slotId);
                    // 如果存储记录创建失败，回滚电池状态（但这里已经在事务中，会自动回滚）
                    throw new RuntimeException("电池存储记录创建失败");
                }
            } catch (Exception e) {
                log.error("创建电池存储记录失败, batteryId: {}, slotId: {}", batteryId, slotId, e);
                throw new RuntimeException("创建电池存储记录失败: " + e.getMessage());
            }
            
            log.info("电池出库入柜成功, batteryId: {}, slotId: {}, operationStaffId: {}", batteryId, slotId, operationStaffId);
            return true;
            
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("电池出库入柜失败, batteryId: {}, slotId: {}, operationStaffId: {}", batteryId, slotId, operationStaffId, e);
            throw new RuntimeException("电池出库入柜失败: " + e.getMessage());
        }
    }

    @Override
public List<Battery> getBatteriesByPage(int pageNum, int pageSize, Long batteryId, String batteryType, String status) {
    try {
        log.info("分页查询电池, pageNum: {}, pageSize: {}, batteryId: {}, batteryType: {}, status: {}", 
                pageNum, pageSize, batteryId, batteryType, status);
        
        // 参数验证
        if (pageNum <= 0) {
            throw new IllegalArgumentException("页码必须大于0");
        }
        if (pageSize <= 0 || pageSize > 1000) {
            throw new IllegalArgumentException("每页大小必须在1-1000之间");
        }
        
        int offset = (pageNum - 1) * pageSize;
        return batteryMapper.getBatteriesByPage(offset, pageSize, batteryId, batteryType, status);
    } catch (IllegalArgumentException e) {
        log.warn("参数验证失败: {}", e.getMessage());
        throw e;
    } catch (Exception e) {
        log.error("分页查询电池失败", e);
        throw new RuntimeException("分页查询电池失败: " + e.getMessage());
    }
}

@Override
public int countBatteriesByCondition(Long batteryId, String batteryType, String status) {
    try {
        log.info("统计电池数量, batteryId: {}, batteryType: {}, status: {}", batteryId, batteryType, status);
        return batteryMapper.countBatteriesByCondition(batteryId, batteryType, status);
    } catch (Exception e) {
        log.error("统计电池数量失败", e);
        throw new RuntimeException("统计电池数量失败: " + e.getMessage());
    }
}

@Override
@Transactional
public SwapOrder takeBatteryFromSlot(Long userId, Long slotId) {
    try {
        log.info("用户从槽位取出电池, userId: {}, slotId: {}", userId, slotId);
        
        // 参数验证
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }
        if (slotId == null || slotId <= 0) {
            throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
        }
        
        // 步骤1：检查槽位状态，如果是occupied才有电池，如果是available则没有电池
        Slot slot = slotMapper.getSlotById(slotId);
        if (slot == null) {
            throw new RuntimeException("槽位不存在，slotId: " + slotId);
        }
        
        if (!"occupied".equals(slot.getSlotStatus())) {
            throw new RuntimeException("槽位中没有电池，槽位状态为: " + slot.getSlotStatus());
        }
        
        // 获取槽内的电池ID
        BatteryStorageRecord storageRecord = batteryStorageRecordMapper.getCurrentStorageRecordBySlotId(slotId);
        if (storageRecord == null || storageRecord.getBatteryId() == null) {
            throw new RuntimeException("槽位中未找到电池，slotId: " + slotId);
        }
        Long batteryId = storageRecord.getBatteryId();
        log.info("槽位中找到电池, slotId: {}, batteryId: {}", slotId, batteryId);
        
        // 获取电池信息，用于记录开始健康度
        Battery battery = batteryMapper.getBatteryById(batteryId);
        if (battery == null) {
            throw new RuntimeException("电池不存在，batteryId: " + batteryId);
        }
        
        // 步骤2：检查swaporder表，检查该用户是否存在pending_payment或charging状态的订单
        List<SwapOrder> userOrders = swapOrderMapper.getSwapOrdersByUserId(userId);
        for (SwapOrder order : userOrders) {
            String orderStatus = order.getOrderStatus();
            if ("pending_payment".equals(orderStatus) || "charging".equals(orderStatus)) {
                throw new RuntimeException("用户存在进行中的订单，无法取出电池。订单ID: " + order.getOrderId() + ", 状态: " + orderStatus);
            }
        }
        log.info("用户无进行中的订单，可以继续");
        
        // 步骤3：选择用户可用的换电套餐（battery_plan）并扣减次数（如适用）
        Subscription selectedSubscription = selectAndConsumeSwapSubscription(userId);
        Long policyId = selectedSubscription.getPolicyId();
        Long batteryPlanId = selectedSubscription.getBatteryPlanId();
        if (batteryPlanId == null) {
            throw new RuntimeException("选中的换电订阅未配置电池套餐，无法取出电池");
        }
        log.info("确定电池套餐ID: {}, policyId(可为空): {}, userId: {}", batteryPlanId, policyId, userId);
        
        // 步骤4：生成换电订单
        SwapOrder swapOrder = new SwapOrder();
        swapOrder.setUserId(userId);
        swapOrder.setBatteryId(batteryId);
        swapOrder.setPolicyId(policyId);
        swapOrder.setBatteryPlanId(batteryPlanId);
        swapOrder.setSwapType("normal");
        swapOrder.setStartTime(LocalDateTime.now());
        swapOrder.setOrderStatus("charging"); // 状态为进行中
        swapOrder.setBeginBatteryHealth(battery.getCurrentHealthPercentage()); // 记录取电池时的健康度
        swapOrder.setTotalAmount(BigDecimal.ZERO);
        
        int result = swapOrderMapper.addSwapOrder(swapOrder);
        if (result <= 0) {
            throw new RuntimeException("创建换电订单失败");
        }
        
        log.info("换电订单创建成功, orderId: {}, userId: {}, batteryId: {}", swapOrder.getOrderId(), userId, batteryId);
        
        // 步骤4.5：创建支付记录（取出时创建，amount初始为0，归还时再更新）
        try {
            Payment payment = new Payment();
            payment.setUserId(userId);
            payment.setType("swap");
            payment.setRelatedId(swapOrder.getOrderId());
            payment.setAmount(BigDecimal.ZERO);
            payment.setCreatedTime(LocalDateTime.now());

            int paymentResult = paymentMapper.insertPayment(payment);
            if (paymentResult <= 0) {
                throw new RuntimeException("创建换电支付记录失败");
            }
            log.info("换电支付记录创建成功, paymentId: {}, userId: {}, orderId: {}",
                    payment.getPaymentId(), userId, swapOrder.getOrderId());
        } catch (Exception e) {
            log.error("创建换电支付记录失败, userId: {}, orderId: {}", userId, swapOrder.getOrderId(), e);
            throw new RuntimeException("创建换电支付记录失败: " + e.getMessage());
        }
        
        // 步骤5：更改电池状态为 charging
        try {
            int statusUpdateResult = batteryMapper.updateBatteryStatus(batteryId, "charging");
            if (statusUpdateResult <= 0) {
                throw new RuntimeException("更新电池状态失败，batteryId: " + batteryId);
            }
            log.info("电池状态更新成功, batteryId: {}, status: charging", batteryId);
        } catch (Exception e) {
            log.error("更新电池状态失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("更新电池状态失败: " + e.getMessage());
        }
        
        // 步骤6：在电池存储记录中记录移出时间
        try {
            int completeResult = batteryStorageRecordService.completeStorageRecord(
                storageRecord.getRecordId(), 
                LocalDateTime.now()
            );
            if (completeResult <= 0) {
                throw new RuntimeException("完成电池存储记录失败，recordId: " + storageRecord.getRecordId());
            }
            log.info("电池存储记录完成成功, recordId: {}, removedTime: {}", storageRecord.getRecordId(), LocalDateTime.now());
        } catch (Exception e) {
            log.error("完成电池存储记录失败, recordId: {}", storageRecord.getRecordId(), e);
            throw new RuntimeException("完成电池存储记录失败: " + e.getMessage());
        }
        
        // 更新槽位状态为 available
        try {
            int slotStatusResult = slotMapper.updateSlotStatus(slotId, "available");
            if (slotStatusResult <= 0) {
                log.warn("更新槽位状态失败，slotId: {}, 但不影响主流程", slotId);
            } else {
                log.info("槽位状态更新成功, slotId: {}, status: available", slotId);
            }
        } catch (Exception e) {
            log.error("更新槽位状态失败, slotId: {}", slotId, e);
            // 槽位状态更新失败不影响主流程，只记录错误
        }
        
        // 步骤7：完成电池部署记录
        try {
            boolean deploymentRecordResult = batteryDeploymentRecordService.recordBatteryDeployment(
                batteryId,                    // battery_id
                "swapout",                    // event_type（电池出柜）
                "in_cabinet",                 // from_status（从柜中）
                "charging",                   // to_status（换电中）
                "user",                       // operator_type（用户操作）
                userId,                       // operator_id（用户ID）
                "用户取电池出柜"                // notes
            );
            
            if (deploymentRecordResult) {
                log.info("电池部署记录创建成功, batteryId: {}, userId: {}", batteryId, userId);
            } else {
                log.warn("电池部署记录创建失败, batteryId: {}, userId: {}", batteryId, userId);
                // 记录创建失败不影响整个流程，只记录警告
            }
        } catch (Exception e) {
            log.error("创建电池部署记录失败, batteryId: {}, userId: {}", batteryId, userId, e);
            // 记录创建失败不影响整个流程，只记录错误
        }
        
        return swapOrder;
        
    } catch (IllegalArgumentException e) {
        log.warn("参数验证失败: {}", e.getMessage());
        throw e;
    } catch (RuntimeException e) {
        log.warn("业务逻辑错误: {}", e.getMessage());
        throw e;
    } catch (Exception e) {
        log.error("用户从槽位取出电池失败, userId: {}, slotId: {}", userId, slotId, e);
        throw new RuntimeException("用户从槽位取出电池失败: " + e.getMessage());
    }
}

/**
 * 确定换电订单的policy_id
 * 优先查找用户的swap订阅，如果没有则使用标准策略（type为standard的active策略）
 */
private Long determinePolicyIdForSwap(Long userId) {
    try {
        // 第一步：查找subscription表
        // 条件：userId匹配，subscription_type为"swap"，status为"effective"
        List<Subscription> subscriptions = subscriptionMapper.getSubscriptionsByUserId(userId);
        for (Subscription subscription : subscriptions) {
            if ("swap".equals(subscription.getSubscriptionType()) 
                && "effective".equals(subscription.getStatus())) {
                Long policyId = subscription.getPolicyId();
                if (policyId != null) {
                    log.info("从用户订阅获取policy_id: {}, userId: {}", policyId, userId);
                    return policyId;
                }
            }
        }
        
        // 第二步：如果没有找到订阅，查找标准策略
        // 条件：applicable_resource为"charging_cabinet"，type为"standard"，status为active，且当前时间在有效期内
        LocalDateTime currentTime = LocalDateTime.now();
        PriceStrategy standardStrategy = priceStrategyMapper.getStandardPriceStrategyByResource("charging_cabinet", currentTime);
        if (standardStrategy != null && standardStrategy.getPolicyId() != null) {
            log.info("从标准策略获取policy_id: {}, userId: {}, currentTime: {}", standardStrategy.getPolicyId(), userId, currentTime);
            return standardStrategy.getPolicyId();
        }
        
        throw new RuntimeException("无法确定策略ID：用户没有有效的swap订阅，且系统中没有charging_cabinet的标准计费策略");
        
    } catch (Exception e) {
        log.error("确定策略ID失败, userId: {}", userId, e);
        throw new RuntimeException("确定策略ID失败: " + e.getMessage());
    }
}

/**
 * 为换电流程选择用户可用的 swap 类型订阅（电池套餐），并在有记次套餐时扣减 remaining_times。
 * 规则：
 * 1. 仅考虑 status 为 active 且 subscription_type 为 "swap" 且 batteryPlanId 不为空的订阅；
 * 2. 如果存在 remainingTimes 不为 null 且大于 0 的套餐，优先在这些套餐中按 startTime 最早的选择，并将 remainingTimes 减 1；
 *    当 remainingTimes 减为 0 时，将该订阅状态置为 "inactive"；
 * 3. 如果不存在记次套餐，则在 remainingTimes 为空的套餐中按 startTime 最早的选择；
 * 4. 如果用户没有任何满足条件的订阅，则抛出异常，禁止取电池。
 */
private Subscription selectAndConsumeSwapSubscription(Long userId) {
    try {
        List<Subscription> activeSubscriptions = subscriptionMapper.getActiveSubscriptionsByUserId(userId);
        if (activeSubscriptions == null || activeSubscriptions.isEmpty()) {
            throw new RuntimeException("用户没有任何活跃订阅，无法取出电池");
        }

        activeSubscriptions.sort((a, b) -> {
            LocalDateTime sa = a.getStartTime();
            LocalDateTime sb = b.getStartTime();
            if (sa == null && sb == null) {
                return 0;
            }
            if (sa == null) {
                return 1;
            }
            if (sb == null) {
                return -1;
            }
            return sa.compareTo(sb);
        });

        Subscription selected = consumeSwapSubscription(activeSubscriptions, true);
        if (selected == null) {
            selected = consumeSwapSubscription(activeSubscriptions, false);
        }

        if (selected == null) {
            throw new RuntimeException("用户没有可用的换电套餐，无法取出电池");
        }

        return selected;
    } catch (RuntimeException e) {
        throw e;
    } catch (Exception e) {
        log.error("选择用户换电套餐失败, userId: {}", userId, e);
        throw new RuntimeException("选择用户换电套餐失败: " + e.getMessage());
    }
}

private Subscription consumeSwapSubscription(List<Subscription> subscriptions, boolean requireLimitedTimes) {
    LocalDateTime now = LocalDateTime.now();

    for (Subscription subscription : subscriptions) {
        if (!"swap".equals(subscription.getSubscriptionType())) {
            continue;
        }
        if (subscription.getBatteryPlanId() == null) {
            continue;
        }

        Integer remainingTimes = subscription.getRemainingTimes();
        boolean isLimited = remainingTimes != null;
        if (requireLimitedTimes != isLimited) {
            continue;
        }

        LocalDateTime calculatedEnd = calculateSubscriptionEnd(subscription);
        boolean expired = calculatedEnd == null || !calculatedEnd.isAfter(now);
        if (expired) {
            subscriptionMapper.updateSubscriptionStatus(subscription.getSubscriptionId(), "inactive");
            continue;
        }

        if (isLimited) {
            if (remainingTimes <= 0) {
                subscriptionMapper.updateSubscriptionStatus(subscription.getSubscriptionId(), "inactive");
                continue;
            }
            int newRemaining = remainingTimes - 1;
            subscription.setRemainingTimes(newRemaining);
            if (newRemaining <= 0) {
                subscription.setStatus("inactive");
            }

            Subscription update = new Subscription();
            update.setSubscriptionId(subscription.getSubscriptionId());
            update.setRemainingTimes(subscription.getRemainingTimes());
            update.setStatus(subscription.getStatus());

            int updateResult = subscriptionMapper.updateSubscription(update);
            if (updateResult <= 0) {
                throw new RuntimeException("更新换电订阅次数失败，subscriptionId: " + subscription.getSubscriptionId());
            }

            log.info("更新换电订阅次数成功, subscriptionId: {}, remainingTimes: {}, status: {}",
                    subscription.getSubscriptionId(), subscription.getRemainingTimes(), subscription.getStatus());
        }

        return subscription;
    }

    return null;
}

private LocalDateTime calculateSubscriptionEnd(Subscription subscription) {
    LocalDateTime start = subscription.getStartTime();
    Integer durationDays = subscription.getTotalDurationDays();
    if (start != null && durationDays != null && durationDays > 0) {
        return start.plusDays(durationDays);
    }
    return subscription.getEndTime();
}

@Override
@Transactional
public SwapOrder returnBatteryToSlot(Long userId, Long slotId, Long batteryId) {
    try {
        log.info("用户将电池放回槽位, userId: {}, slotId: {}, batteryId: {}", userId, slotId, batteryId);
        
        // 参数验证
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }
        if (slotId == null || slotId <= 0) {
            throw new IllegalArgumentException("槽位ID不能为空或小于等于0");
        }
        if (batteryId == null || batteryId <= 0) {
            throw new IllegalArgumentException("电池ID不能为空或小于等于0");
        }
        
        // 步骤1：检查是否存在该用户的该电池的状态为charging的换电订单
        List<SwapOrder> userOrders = swapOrderMapper.getSwapOrdersByUserId(userId);
        SwapOrder chargingOrder = null;
        for (SwapOrder order : userOrders) {
            if (batteryId.equals(order.getBatteryId()) && "charging".equals(order.getOrderStatus())) {
                chargingOrder = order;
                break;
            }
        }
        
        if (chargingOrder == null) {
            throw new RuntimeException("未找到该用户的该电池的状态为charging的换电订单，userId: " + userId + ", batteryId: " + batteryId);
        }
        log.info("找到charging状态的换电订单, orderId: {}, userId: {}, batteryId: {}", 
                chargingOrder.getOrderId(), userId, batteryId);
        
        // 步骤2：验证槽位
        Slot slot = slotMapper.getSlotById(slotId);
        if (slot == null) {
            throw new RuntimeException("槽位不存在，slotId: " + slotId);
        }
        if (!"available".equals(slot.getSlotStatus())) {
            throw new RuntimeException("槽位已被占用，无法放回电池，slotId: " + slotId + ", status: " + slot.getSlotStatus());
        }
        
        // 步骤3：获取电池信息，用于记录结束健康度
        Battery battery = batteryMapper.getBatteryById(batteryId);
        if (battery == null) {
            throw new RuntimeException("电池不存在，batteryId: " + batteryId);
        }
        
        // 步骤4：直接完成换电订单（不再计算费用）
        LocalDateTime endTime = LocalDateTime.now();

        // 步骤5：更新换电订单：设置结束时间、结束健康度、金额为0，状态为completed
        chargingOrder.setEndTime(endTime);
        chargingOrder.setAfterBatteryHealth(battery.getCurrentHealthPercentage());
        chargingOrder.setTotalAmount(BigDecimal.ZERO);
        chargingOrder.setOrderStatus("completed"); // 订单直接完成

        int updateResult = swapOrderMapper.updateSwapOrder(chargingOrder);
        if (updateResult <= 0) {
            throw new RuntimeException("更新换电订单失败，orderId: " + chargingOrder.getOrderId());
        }
        log.info("换电订单更新成功, orderId: {}", chargingOrder.getOrderId());

        // 步骤6：更新支付记录的金额和完成信息（取出时已创建，归还时更新）
        try {
            Payment existingPayment = paymentMapper.getPaymentByRelatedIdAndType(chargingOrder.getOrderId(), "swap");
            if (existingPayment == null) {
                throw new RuntimeException("未找到对应的支付记录，orderId: " + chargingOrder.getOrderId());
            }
            
            // 更新金额
            int paymentUpdateResult = paymentMapper.updatePaymentAmount(existingPayment.getPaymentId(), BigDecimal.ZERO);
            if (paymentUpdateResult <= 0) {
                throw new RuntimeException("更新换电支付记录失败");
            }
            
            // 换电订单使用套餐，设置支付方式为"套餐"，完成时间为归还时间
            int finishInfoResult = paymentMapper.updatePaymentFinishInfo(
                    existingPayment.getPaymentId(),
                    endTime,
                    "套餐"
            );
            if (finishInfoResult <= 0) {
                log.warn("更新换电支付记录完成信息失败, paymentId: {}", existingPayment.getPaymentId());
            } else {
                log.info("换电支付记录完成信息更新成功（套餐支付）, paymentId: {}, finishTime: {}, paymentMethod: 套餐",
                        existingPayment.getPaymentId(), endTime);
            }
            
            log.info("换电支付记录更新成功, paymentId: {}, userId: {}, orderId: {}, amount: 0",
                    existingPayment.getPaymentId(), userId, chargingOrder.getOrderId());
        } catch (Exception e) {
            log.error("更新换电支付记录失败, userId: {}, orderId: {}", userId, chargingOrder.getOrderId(), e);
            throw new RuntimeException("更新换电支付记录失败: " + e.getMessage());
        }
        
        // 步骤7：更新电池状态为 in_cabinet
        try {
            int statusUpdateResult = batteryMapper.updateBatteryStatus(batteryId, "in_cabinet");
            if (statusUpdateResult <= 0) {
                throw new RuntimeException("更新电池状态失败，batteryId: " + batteryId);
            }
            log.info("电池状态更新成功, batteryId: {}, status: in_cabinet", batteryId);
        } catch (Exception e) {
            log.error("更新电池状态失败, batteryId: {}", batteryId, e);
            throw new RuntimeException("更新电池状态失败: " + e.getMessage());
        }
        
        // 步骤7.5：增加电池循环次数（电池放回槽位，完成一次充放电循环）
        try {
            int cycleIncrementResult = this.incrementCycleCount(batteryId);
            if (cycleIncrementResult <= 0) {
                log.warn("增加电池循环次数失败，batteryId: {}, 但不影响主流程", batteryId);
            } else {
                log.info("电池循环次数增加成功, batteryId: {}", batteryId);
            }
        } catch (Exception e) {
            log.error("增加电池循环次数失败, batteryId: {}, 但不影响主流程", batteryId, e);
            // 循环次数增加失败不影响主流程，只记录错误
        }
        
        // 步骤8：创建电池存储记录
        try {
            BatteryStorageRecord storageRecord = new BatteryStorageRecord();
            storageRecord.setSlotId(slotId);
            storageRecord.setBatteryId(batteryId);
            storageRecord.setStoredTime(LocalDateTime.now());
            
            int storageResult = batteryStorageRecordMapper.addStorageRecord(storageRecord);
            if (storageResult <= 0) {
                throw new RuntimeException("创建电池存储记录失败");
            }
            log.info("电池存储记录创建成功, recordId: {}, slotId: {}, batteryId: {}", 
                    storageRecord.getRecordId(), slotId, batteryId);
        } catch (Exception e) {
            log.error("创建电池存储记录失败, slotId: {}, batteryId: {}", slotId, batteryId, e);
            throw new RuntimeException("创建电池存储记录失败: " + e.getMessage());
        }
        
        // 步骤9：更新槽位状态为 occupied
        try {
            int slotStatusResult = slotMapper.updateSlotStatus(slotId, "occupied");
            if (slotStatusResult <= 0) {
                log.warn("更新槽位状态失败，slotId: {}, 但不影响主流程", slotId);
            } else {
                log.info("槽位状态更新成功, slotId: {}, status: occupied", slotId);
            }
        } catch (Exception e) {
            log.error("更新槽位状态失败, slotId: {}", slotId, e);
            // 槽位状态更新失败不影响主流程，只记录错误
        }
        
        // 步骤10：完成电池部署记录
        try {
            boolean deploymentRecordResult = batteryDeploymentRecordService.recordBatteryDeployment(
                batteryId,                    // battery_id
                "swapin",                     // event_type（电池入柜）
                "charging",                   // from_status（从换电中）
                "in_cabinet",                 // to_status（回到柜中）
                "user",                       // operator_type（用户操作）
                userId,                       // operator_id（用户ID）
                "用户将电池放回槽位"            // notes
            );
            
            if (deploymentRecordResult) {
                log.info("电池部署记录创建成功, batteryId: {}, userId: {}", batteryId, userId);
            } else {
                log.warn("电池部署记录创建失败, batteryId: {}, userId: {}", batteryId, userId);
                // 记录创建失败不影响整个流程，只记录警告
            }
        } catch (Exception e) {
            log.error("创建电池部署记录失败, batteryId: {}, userId: {}", batteryId, userId, e);
            // 记录创建失败不影响整个流程，只记录错误
        }
        
        // 步骤11：增加用户积分（电池放回槽位奖励3点积分）
        try {
            boolean pointsResult = userService.addPoints(userId, new BigDecimal("3"));
            if (pointsResult) {
                log.info("用户积分增加成功, userId: {}, points: 3", userId);
            } else {
                log.warn("用户积分增加失败, userId: {}, 但不影响主流程", userId);
            }
        } catch (Exception e) {
            log.error("增加用户积分失败, userId: {}, 但不影响主流程", userId, e);
            // 积分增加失败不影响主流程，只记录错误
        }
        
        return chargingOrder;
        
    } catch (IllegalArgumentException e) {
        log.warn("参数验证失败: {}", e.getMessage());
        throw e;
    } catch (RuntimeException e) {
        log.warn("业务逻辑错误: {}", e.getMessage());
        throw e;
    } catch (Exception e) {
        log.error("用户将电池放回槽位失败, userId: {}, slotId: {}, batteryId: {}", userId, slotId, batteryId, e);
        throw new RuntimeException("用户将电池放回槽位失败: " + e.getMessage());
    }
}

/**
 * 计算换电订单价格
 * 根据policy_id找到对应的策略的rule_definition，暂时只考虑standard类型
 * 格式：{"type":"standard","hourlyPrice":3.0}
 * 
 * @param policyId 策略ID
 * @param hours 使用时长（小时）
 * @return 总金额（四舍五入保留2位小数）
 */
private BigDecimal calculateSwapOrderPrice(Long policyId, double hours) {
    try {
        if (policyId == null) {
            throw new RuntimeException("策略ID为空，无法计算价格");
        }
        
        // 获取策略
        PriceStrategy priceStrategy = priceStrategyMapper.getPriceStrategyById(policyId);
        if (priceStrategy == null) {
            throw new RuntimeException("计费策略不存在，policyId: " + policyId);
        }
        
        String ruleDefinition = priceStrategy.getRuleDefinition();
        if (ruleDefinition == null || ruleDefinition.trim().isEmpty()) {
            throw new RuntimeException("计费策略的规则定义为空，policyId: " + policyId);
        }
        
        // 解析JSON
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> ruleMap = objectMapper.readValue(ruleDefinition, Map.class);
        
        // 获取策略类型
        String type = (String) ruleMap.get("type");
        if (type == null) {
            throw new RuntimeException("规则定义中缺少type字段，policyId: " + policyId);
        }
        
        if (!"standard".equals(type)) {
            throw new RuntimeException("暂不支持该策略类型: " + type + "，仅支持standard类型");
        }
        
        // 解析hourlyPrice
        Object hourlyPriceObj = ruleMap.get("hourlyPrice");
        if (hourlyPriceObj == null) {
            throw new RuntimeException("standard类型必须包含hourlyPrice字段，policyId: " + policyId);
        }
        
        BigDecimal hourlyPrice;
        if (hourlyPriceObj instanceof Number) {
            hourlyPrice = BigDecimal.valueOf(((Number) hourlyPriceObj).doubleValue());
        } else if (hourlyPriceObj instanceof String) {
            hourlyPrice = new BigDecimal((String) hourlyPriceObj);
        } else {
            throw new RuntimeException("hourlyPrice格式不正确，policyId: " + policyId);
        }
        
        if (hourlyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("hourlyPrice必须大于0，policyId: " + policyId);
        }
        
        // 计算总金额：时长 * 每小时价格，四舍五入保留2位小数
        BigDecimal totalAmount = hourlyPrice.multiply(BigDecimal.valueOf(hours))
                .setScale(2, RoundingMode.HALF_UP);
        
        log.info("换电订单价格计算: policyId: {}, hourlyPrice: {}, hours: {}, totalAmount: {}", 
                policyId, hourlyPrice, hours, totalAmount);
        
        return totalAmount;
        
    } catch (Exception e) {
        log.error("计算换电订单价格失败, policyId: {}, hours: {}", policyId, hours, e);
        throw new RuntimeException("计算换电订单价格失败: " + e.getMessage());
    }
}

@Override
@Transactional
public boolean paySwapOrder(Long userId, Long orderId) {
    try {
        log.info("支付换电订单, userId: {}, orderId: {}", userId, orderId);
        
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("订单ID不能为空或小于等于0");
        }
        
        // 获取订单信息
        SwapOrder order = swapOrderMapper.getSwapOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("换电订单不存在，orderId: " + orderId);
        }
        
        // 验证订单是否属于该用户
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不属于该用户，userId: " + userId + ", orderId: " + orderId);
        }
        
        // 验证订单状态，只有待支付状态的订单才能支付
        if (!"pending_payment".equals(order.getOrderStatus())) {
            throw new RuntimeException("只有待支付状态的订单才能支付，当前状态: " + order.getOrderStatus());
        }
        
        // TODO: 后续可以在这里接入支付宝等支付服务
        // 目前默认直接成功
        boolean paymentSuccess = processSwapPayment(order);
        
        if (paymentSuccess) {
            // 更新订单状态为已完成
            int result = swapOrderMapper.updateSwapOrderStatus(orderId, "completed");
            if (result > 0) {
                log.info("支付成功，订单状态已更新为completed, userId: {}, orderId: {}", userId, orderId);
                return true;
            } else {
                log.error("支付成功但更新订单状态失败, userId: {}, orderId: {}", userId, orderId);
                throw new RuntimeException("更新订单状态失败");
            }
        } else {
            log.warn("支付失败, userId: {}, orderId: {}", userId, orderId);
            return false;
        }
    } catch (IllegalArgumentException e) {
        log.warn("参数验证失败: {}", e.getMessage());
        throw e;
    } catch (RuntimeException e) {
        log.warn("业务逻辑错误: {}", e.getMessage());
        throw e;
    } catch (Exception e) {
        log.error("支付换电订单失败, userId: {}, orderId: {}", userId, orderId, e);
        throw new RuntimeException("支付换电订单失败: " + e.getMessage());
    }
}

/**
 * 处理换电订单支付逻辑
 * 目前默认返回成功，后续可以扩展接入支付宝等支付服务
 * @param order 订单信息
 * @return 支付是否成功
 */
private boolean processSwapPayment(SwapOrder order) {
    // TODO: 后续可以在这里接入支付宝等支付服务
    // 例如：
    // - 调用支付宝支付接口
    // - 处理支付回调
    // - 验证支付结果等
    // 参考文档：支付宝支付服务集成文档
    
    // 目前默认返回成功
    log.info("处理换电订单支付, orderId: {}, amount: {}", order.getOrderId(), order.getTotalAmount());
    return true;
}
}