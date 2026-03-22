package com.chargelink.chargelink.service.impl;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.BatterySwapCabinet;
import com.chargelink.chargelink.domain.Slot;
import com.chargelink.chargelink.mapper.BatterySwapCabinetMapper;
import com.chargelink.chargelink.mapper.ChargingStationMapper;
import com.chargelink.chargelink.mapper.SlotMapper;
import com.chargelink.chargelink.service.BatterySwapCabinetService;
import com.chargelink.chargelink.DTO.PageResult;

@Slf4j
@Service
public class BatterySwapCabinetServiceImpl implements BatterySwapCabinetService {
    
    @Autowired
    private BatterySwapCabinetMapper batterySwapCabinetMapper;
    
    @Autowired
    private ChargingStationMapper chargingStationMapper;
    
    @Autowired
    private SlotMapper slotMapper;

    @Override
    public List<BatterySwapCabinet> getAllBatterySwapCabinets() {
        try {
            log.info("获取所有换电柜信息");
            return batterySwapCabinetMapper.getAllBatterySwapCabinets();
        } catch (Exception e) {
            log.error("获取换电柜列表失败", e);
            throw new RuntimeException("获取换电柜列表失败: " + e.getMessage());
        }
    }

    @Override
    public BatterySwapCabinet getBatterySwapCabinetById(Long deviceId) {
        try {
            log.info("根据ID获取换电柜信息, deviceId: {}", deviceId);
            if (deviceId == null || deviceId <= 0) {
                throw new IllegalArgumentException("设备ID不能为空或小于等于0");
            }
            
            BatterySwapCabinet cabinet = batterySwapCabinetMapper.getBatterySwapCabinetById(deviceId);
            if (cabinet == null) {
                throw new RuntimeException("换电柜不存在，deviceId: " + deviceId);
            }
            return cabinet;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取换电柜信息失败, deviceId: {}", deviceId, e);
            throw new RuntimeException("获取换电柜信息失败: " + e.getMessage());
        }
    }

    @Override
    public List<BatterySwapCabinet> getBatterySwapCabinetsByStationId(Long stationId) {
        try {
            log.info("根据充电站ID获取换电柜, stationId: {}", stationId);
            if (stationId == null || stationId <= 0) {
                throw new IllegalArgumentException("充电站ID不能为空或小于等于0");
            }
            return batterySwapCabinetMapper.getBatterySwapCabinetsByStationId(stationId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据充电站ID获取换电柜失败, stationId: {}", stationId, e);
            throw new RuntimeException("获取换电柜列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addBatterySwapCabinet(BatterySwapCabinet batterySwapCabinet) {
        try {
            log.info("添加新换电柜: {}", batterySwapCabinet.getDeviceName());
            
            // 参数验证
            validateBatterySwapCabinet(batterySwapCabinet);
            
            // 验证充电站是否存在
            if (chargingStationMapper.getChargingStationById(batterySwapCabinet.getStationId()) == null) {
                throw new RuntimeException("充电站不存在，stationId: " + batterySwapCabinet.getStationId());
            }
            
            // 验证槽位数量
            if (batterySwapCabinet.getTotalSlots() == null || batterySwapCabinet.getTotalSlots() <= 0) {
                throw new IllegalArgumentException("总槽位数量必须大于0");
            }
            if (batterySwapCabinet.getAvailableSlots() == null) {
                batterySwapCabinet.setAvailableSlots(batterySwapCabinet.getTotalSlots());
            }
            if (batterySwapCabinet.getAvailableSlots() > batterySwapCabinet.getTotalSlots()) {
                throw new IllegalArgumentException("可用槽位数量不能大于总槽位数量");
            }
            
            int result = batterySwapCabinetMapper.addBatterySwapCabinet(batterySwapCabinet);
            if (result <= 0) {
                log.error("换电柜添加失败，数据库返回0行受影响");
                throw new RuntimeException("换电柜添加失败");
            }

            Long deviceId = batterySwapCabinet.getDeviceId();
            if (deviceId == null) {
                log.error("换电柜添加后未获取到deviceId");
                throw new RuntimeException("换电柜添加失败，未获取到设备ID");
            }

            String qrcode = String.format("SC%010d", deviceId);
            batterySwapCabinet.setQrcode(qrcode);
            int qrUpdateResult = batterySwapCabinetMapper.updateBatterySwapCabinetQrcode(deviceId, qrcode);
            if (qrUpdateResult <= 0) {
                log.error("换电柜二维码更新失败, deviceId: {}", deviceId);
                throw new RuntimeException("换电柜二维码生成失败");
            }

            // 自动创建对应数量的槽位
            Integer totalSlots = batterySwapCabinet.getTotalSlots();
            if (totalSlots != null && totalSlots > 0) {
                try {
                    for (int i = 1; i <= totalSlots; i++) {
                        Slot slot = new Slot();
                        slot.setCabinetId(deviceId);
                        slot.setSlotNumber(i);
                        slot.setSlotType("standard"); // 默认类型
                        slot.setSlotStatus("available"); // 默认状态为可用
                        slot.setDoorLockStatus("locked"); // 默认门锁状态为锁定
                        
                        int slotResult = slotMapper.addSlot(slot);
                        if (slotResult <= 0) {
                            log.error("创建槽位失败, cabinetId: {}, slotNumber: {}", deviceId, i);
                            throw new RuntimeException("创建槽位失败，槽位编号: " + i);
                        }
                    }
                    log.info("成功创建 {} 个槽位, cabinetId: {}", totalSlots, deviceId);
                } catch (Exception e) {
                    log.error("创建槽位失败, cabinetId: {}, totalSlots: {}", deviceId, totalSlots, e);
                    throw new RuntimeException("创建槽位失败: " + e.getMessage());
                }
            }

            log.info("换电柜添加成功, deviceId: {}, qrcode: {}, totalSlots: {}", deviceId, qrcode, totalSlots);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("换电柜参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加换电柜失败: {}", batterySwapCabinet, e);
            throw new RuntimeException("添加换电柜失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateBatterySwapCabinet(BatterySwapCabinet batterySwapCabinet) {
        try {
            log.info("更新换电柜信息, deviceId: {}", batterySwapCabinet.getDeviceId());
            
            // 参数验证
            validateBatterySwapCabinet(batterySwapCabinet);
            
            // 验证换电柜是否存在
            BatterySwapCabinet existing = batterySwapCabinetMapper.getBatterySwapCabinetById(batterySwapCabinet.getDeviceId());
            if (existing == null) {
                throw new RuntimeException("换电柜不存在，deviceId: " + batterySwapCabinet.getDeviceId());
            }
            
            // 验证充电站是否存在
            if (chargingStationMapper.getChargingStationById(batterySwapCabinet.getStationId()) == null) {
                throw new RuntimeException("充电站不存在，stationId: " + batterySwapCabinet.getStationId());
            }
            
            int result = batterySwapCabinetMapper.updateBatterySwapCabinet(batterySwapCabinet);
            log.info("换电柜更新成功, deviceId: {}", batterySwapCabinet.getDeviceId());
            return result;
        } catch (Exception e) {
            log.error("更新换电柜失败, deviceId: {}", batterySwapCabinet.getDeviceId(), e);
            throw new RuntimeException("更新换电柜失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteBatterySwapCabinet(Long deviceId) {
        try {
            log.info("删除换电柜, deviceId: {}", deviceId);
            
            if (deviceId == null || deviceId <= 0) {
                throw new IllegalArgumentException("设备ID不能为空或小于等于0");
            }
            
            // 验证换电柜是否存在
            BatterySwapCabinet existing = batterySwapCabinetMapper.getBatterySwapCabinetById(deviceId);
            if (existing == null) {
                throw new RuntimeException("换电柜不存在，deviceId: " + deviceId);
            }
            
            int result = batterySwapCabinetMapper.deleteBatterySwapCabinet(deviceId);
            log.info("换电柜删除成功, deviceId: {}", deviceId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除换电柜失败, deviceId: {}", deviceId, e);
            throw new RuntimeException("删除换电柜失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateBatterySwapCabinetStatus(Long deviceId, String status) {
        try {
            log.info("更新换电柜状态, deviceId: {}, status: {}", deviceId, status);
            
            if (deviceId == null || deviceId <= 0) {
                throw new IllegalArgumentException("设备ID不能为空或小于等于0");
            }
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("状态不能为空");
            }
            
            // 验证换电柜是否存在
            BatterySwapCabinet existing = batterySwapCabinetMapper.getBatterySwapCabinetById(deviceId);
            if (existing == null) {
                throw new RuntimeException("换电柜不存在，deviceId: " + deviceId);
            }
            
            int result = batterySwapCabinetMapper.updateBatterySwapCabinetStatus(deviceId, status);
            log.info("换电柜状态更新成功, deviceId: {}, status: {}", deviceId, status);
            return result;
        } catch (Exception e) {
            log.error("更新换电柜状态失败, deviceId: {}, status: {}", deviceId, status, e);
            throw new RuntimeException("更新换电柜状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateAvailableSlots(Long deviceId, Integer availableSlots) {
        try {
            log.info("更新换电柜可用槽位, deviceId: {}, availableSlots: {}", deviceId, availableSlots);
            
            if (deviceId == null || deviceId <= 0) {
                throw new IllegalArgumentException("设备ID不能为空或小于等于0");
            }
            if (availableSlots == null || availableSlots < 0) {
                throw new IllegalArgumentException("可用槽位数量不能为负数");
            }
            
            // 验证换电柜是否存在并获取总槽位
            BatterySwapCabinet existing = batterySwapCabinetMapper.getBatterySwapCabinetById(deviceId);
            if (existing == null) {
                throw new RuntimeException("换电柜不存在，deviceId: " + deviceId);
            }
            if (availableSlots > existing.getTotalSlots()) {
                throw new IllegalArgumentException("可用槽位数量不能大于总槽位数量");
            }
            
            int result = batterySwapCabinetMapper.updateAvailableSlots(deviceId, availableSlots);
            log.info("换电柜可用槽位更新成功, deviceId: {}, availableSlots: {}", deviceId, availableSlots);
            return result;
        } catch (Exception e) {
            log.error("更新换电柜可用槽位失败, deviceId: {}, availableSlots: {}", deviceId, availableSlots, e);
            throw new RuntimeException("更新可用槽位失败: " + e.getMessage());
        }
    }

    /**
     * 验证换电柜参数
     */
    private void validateBatterySwapCabinet(BatterySwapCabinet batterySwapCabinet) {
        if (batterySwapCabinet == null) {
            throw new IllegalArgumentException("换电柜信息不能为空");
        }
        if (batterySwapCabinet.getStationId() == null || batterySwapCabinet.getStationId() <= 0) {
            throw new IllegalArgumentException("充电站ID不能为空或小于等于0");
        }
        if (batterySwapCabinet.getDeviceName() == null || batterySwapCabinet.getDeviceName().trim().isEmpty()) {
            throw new IllegalArgumentException("设备名称不能为空");
        }
        if (batterySwapCabinet.getStatus() == null || batterySwapCabinet.getStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("状态不能为空");
        }
    }

    @Override
    public PageResult<BatterySwapCabinet> getBatterySwapCabinetsByPage(Integer currentPage, Integer pageSize, Long stationId, String status) {
        // 参数验证
        if (currentPage == null || currentPage <= 0) {
            currentPage = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10;
        }

        try {
            log.debug("分页查询换电柜, currentPage: {}, pageSize: {}, stationId: {}, status: {}", 
                     currentPage, pageSize, stationId, status);

            // 计算偏移量
            int offset = (currentPage - 1) * pageSize;

            // 查询分页数据
            List<BatterySwapCabinet> batterySwapCabinets = batterySwapCabinetMapper.getBatterySwapCabinetsByPage(offset, pageSize, stationId, status);

            // 查询总记录数
            long total = batterySwapCabinetMapper.countBatterySwapCabinets(stationId, status);

            // 计算总页数
            int totalPages = (int) Math.ceil((double) total / pageSize);
            
            // 构建分页结果
            PageResult<BatterySwapCabinet> pageResult = new PageResult<>();
            pageResult.setCurrentPage(currentPage);
            pageResult.setPageSize(pageSize);
            pageResult.setTotal(total);
            pageResult.setTotalPages(totalPages);
            pageResult.setList(batterySwapCabinets);

            log.info("分页查询换电柜成功, currentPage: {}, pageSize: {}, total: {}", 
                    currentPage, pageSize, total);
            return pageResult;
        } catch (Exception e) {
            log.error("分页查询换电柜失败, currentPage: {}, pageSize: {}, stationId: {}, status: {}", 
                     currentPage, pageSize, stationId, status, e);
            throw new RuntimeException("分页查询换电柜失败", e);
        }
    }
}