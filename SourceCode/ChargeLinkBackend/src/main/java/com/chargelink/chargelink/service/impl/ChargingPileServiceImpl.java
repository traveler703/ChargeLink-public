package com.chargelink.chargelink.service.impl;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.ChargingPile;
import com.chargelink.chargelink.domain.ChargingStation;
import com.chargelink.chargelink.mapper.ChargingPileMapper;
import com.chargelink.chargelink.mapper.ChargingStationMapper;
import com.chargelink.chargelink.service.ChargingPileService;
import com.chargelink.chargelink.DTO.PageResult;

@Slf4j
@Service
public class ChargingPileServiceImpl implements ChargingPileService {
    
    @Autowired
    private ChargingPileMapper chargingPileMapper;

    @Autowired
    private ChargingStationMapper chargingStationMapper;

    @Override
    public List<ChargingPile> getAllChargingPiles() {
        try {
            log.debug("获取所有充电桩列表");
            List<ChargingPile> chargingPiles = chargingPileMapper.getAllChargingPiles();
            log.info("成功获取 {} 个充电桩", chargingPiles.size());
            return chargingPiles;
        } catch (Exception e) {
            log.error("获取所有充电桩列表失败", e);
            throw new RuntimeException("获取充电桩列表失败", e);
        }
    }

    @Override
    public ChargingPile getChargingPileById(Long deviceId) {
        if (deviceId == null || deviceId <= 0) {
            log.warn("获取充电桩信息失败：设备ID无效, deviceId: {}", deviceId);
            throw new IllegalArgumentException("设备ID不能为空且必须大于0");
        }

        try {
            log.debug("根据ID获取充电桩信息, deviceId: {}", deviceId);
            ChargingPile chargingPile = chargingPileMapper.getChargingPileById(deviceId);
            if (chargingPile == null) {
                log.warn("充电桩不存在, deviceId: {}", deviceId);
                throw new RuntimeException("充电桩不存在，deviceId: " + deviceId);
            }
            log.debug("成功获取充电桩信息, deviceId: {}", deviceId);
            return chargingPile;
        } catch (RuntimeException e) {
            throw e; // 重新抛出业务异常
        } catch (Exception e) {
            log.error("根据ID获取充电桩信息失败, deviceId: {}", deviceId, e);
            throw new RuntimeException("获取充电桩信息失败", e);
        }
    }

    @Override
    public List<ChargingPile> getChargingPilesByStationId(Long stationId) {
        if (stationId == null || stationId <= 0) {
            log.warn("获取充电站充电桩失败：充电站ID无效, stationId: {}", stationId);
            throw new IllegalArgumentException("充电站ID不能为空且必须大于0");
        }

        try {
            log.debug("根据充电站ID获取充电桩列表, stationId: {}", stationId);
            
            // 验证充电站是否存在
            ChargingStation station = chargingStationMapper.getChargingStationById(stationId);
            if (station == null) {
                log.warn("充电站不存在, stationId: {}", stationId);
                throw new RuntimeException("充电站不存在，stationId: " + stationId);
            }

            List<ChargingPile> chargingPiles = chargingPileMapper.getChargingPilesByStationId(stationId);
            log.info("成功获取充电站 {} 的 {} 个充电桩", stationId, chargingPiles.size());
            return chargingPiles;
        } catch (RuntimeException e) {
            throw e; // 重新抛出业务异常
        } catch (Exception e) {
            log.error("根据充电站ID获取充电桩列表失败, stationId: {}", stationId, e);
            throw new RuntimeException("获取充电站充电桩列表失败", e);
        }
    }

    @Override
    @Transactional
    public int addChargingPile(ChargingPile chargingPile) {
        if (chargingPile == null) {
            log.warn("添加充电桩失败：充电桩对象为空");
            throw new IllegalArgumentException("充电桩对象不能为空");
        }

        // 参数验证
        if (chargingPile.getStationId() == null) {
            throw new IllegalArgumentException("充电站ID不能为空");
        }
        if (chargingPile.getDeviceName() == null || chargingPile.getDeviceName().trim().isEmpty()) {
            throw new IllegalArgumentException("设备名称不能为空");
        }
        if (chargingPile.getStatus() == null) {
            throw new IllegalArgumentException("设备状态不能为空");
        }

        try {
            log.debug("开始添加充电桩, stationId: {}, deviceName: {}", 
                     chargingPile.getStationId(), chargingPile.getDeviceName());

            // 验证充电站是否存在
            ChargingStation station = chargingStationMapper.getChargingStationById(chargingPile.getStationId());
            if (station == null) {
                log.warn("添加充电桩失败：充电站不存在, stationId: {}", chargingPile.getStationId());
                throw new RuntimeException("充电站不存在，stationId: " + chargingPile.getStationId());
            }

            int result = chargingPileMapper.addChargingPile(chargingPile);
            if (result <= 0) {
                log.error("充电桩添加失败，数据库返回0行受影响");
                throw new RuntimeException("充电桩添加失败");
            }

            // 生成二维码并回写
            Long deviceId = chargingPile.getDeviceId();
            if (deviceId == null) {
                log.error("充电桩添加后未获取到deviceId");
                throw new RuntimeException("充电桩添加失败，未获取到设备ID");
            }
            String qrcode = String.format("CP%010d", deviceId);
            chargingPile.setQrcode(qrcode);

            int qrUpdateResult = chargingPileMapper.updateChargingPileQrcode(deviceId, qrcode);
            if (qrUpdateResult <= 0) {
                log.error("充电桩二维码更新失败, deviceId: {}", deviceId);
                throw new RuntimeException("充电桩二维码生成失败");
            }

            log.info("充电桩添加成功, deviceId: {}, stationId: {}, qrcode: {}", 
                    deviceId, chargingPile.getStationId(), qrcode);
            return result;
        } catch (RuntimeException e) {
            throw e; // 重新抛出业务异常
        } catch (Exception e) {
            log.error("添加充电桩失败, stationId: {}, deviceName: {}", 
                     chargingPile.getStationId(), chargingPile.getDeviceName(), e);
            throw new RuntimeException("添加充电桩失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public int updateChargingPile(ChargingPile chargingPile) {
        if (chargingPile == null) {
            log.warn("更新充电桩失败：充电桩对象为空");
            throw new IllegalArgumentException("充电桩对象不能为空");
        }

        if (chargingPile.getDeviceId() == null || chargingPile.getDeviceId() <= 0) {
            log.warn("更新充电桩失败：设备ID无效, deviceId: {}", chargingPile.getDeviceId());
            throw new IllegalArgumentException("设备ID不能为空且必须大于0");
        }

        try {
            log.debug("开始更新充电桩信息, deviceId: {}", chargingPile.getDeviceId());

            // 验证充电桩是否存在
            ChargingPile existingPile = chargingPileMapper.getChargingPileById(chargingPile.getDeviceId());
            if (existingPile == null) {
                log.warn("更新充电桩失败：充电桩不存在, deviceId: {}", chargingPile.getDeviceId());
                throw new RuntimeException("充电桩不存在，deviceId: " + chargingPile.getDeviceId());
            }

            // 如果更新了充电站ID，需要验证新的充电站是否存在
            if (chargingPile.getStationId() != null && 
                !chargingPile.getStationId().equals(existingPile.getStationId())) {
                ChargingStation station = chargingStationMapper.getChargingStationById(chargingPile.getStationId());
                if (station == null) {
                    log.warn("更新充电桩失败：新的充电站不存在, stationId: {}", chargingPile.getStationId());
                    throw new RuntimeException("充电站不存在，stationId: " + chargingPile.getStationId());
                }
            }

            int result = chargingPileMapper.updateChargingPile(chargingPile);
            if (result > 0) {
                log.info("充电桩更新成功, deviceId: {}", chargingPile.getDeviceId());
            } else {
                log.warn("充电桩更新失败，数据库返回0行受影响, deviceId: {}", chargingPile.getDeviceId());
                throw new RuntimeException("充电桩更新失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e; // 重新抛出业务异常
        } catch (Exception e) {
            log.error("更新充电桩失败, deviceId: {}", chargingPile.getDeviceId(), e);
            throw new RuntimeException("更新充电桩失败", e);
        }
    }

    @Override
    @Transactional
    public int deleteChargingPile(Long deviceId) {
        if (deviceId == null || deviceId <= 0) {
            log.warn("删除充电桩失败：设备ID无效, deviceId: {}", deviceId);
            throw new IllegalArgumentException("设备ID不能为空且必须大于0");
        }

        try {
            log.debug("开始删除充电桩, deviceId: {}", deviceId);

            // 验证充电桩是否存在
            ChargingPile existingPile = chargingPileMapper.getChargingPileById(deviceId);
            if (existingPile == null) {
                log.warn("删除充电桩失败：充电桩不存在, deviceId: {}", deviceId);
                throw new RuntimeException("充电桩不存在，deviceId: " + deviceId);
            }

            int result = chargingPileMapper.deleteChargingPile(deviceId);
            if (result > 0) {
                log.info("充电桩删除成功, deviceId: {}", deviceId);
            } else {
                log.warn("充电桩删除失败，数据库返回0行受影响, deviceId: {}", deviceId);
                throw new RuntimeException("充电桩删除失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e; // 重新抛出业务异常
        } catch (Exception e) {
            log.error("删除充电桩失败, deviceId: {}", deviceId, e);
            throw new RuntimeException("删除充电桩失败", e);
        }
    }

    @Override
    @Transactional
    public int updateChargingPileStatus(Long deviceId, String status) {
        if (deviceId == null || deviceId <= 0) {
            log.warn("更新充电桩状态失败：设备ID无效, deviceId: {}", deviceId);
            throw new IllegalArgumentException("设备ID不能为空且必须大于0");
        }

        if (status == null || status.trim().isEmpty()) {
            log.warn("更新充电桩状态失败：状态参数无效, status: {}", status);
            throw new IllegalArgumentException("状态参数不能为空");
        }

        try {
            log.debug("开始更新充电桩状态, deviceId: {}, status: {}", deviceId, status);

            // 验证充电桩是否存在
            ChargingPile existingPile = chargingPileMapper.getChargingPileById(deviceId);
            if (existingPile == null) {
                log.warn("更新充电桩状态失败：充电桩不存在, deviceId: {}", deviceId);
                throw new RuntimeException("充电桩不存在，deviceId: " + deviceId);
            }

            int result = chargingPileMapper.updateChargingPileStatus(deviceId, status);
            if (result > 0) {
                log.info("充电桩状态更新成功, deviceId: {}, status: {}", deviceId, status);
            } else {
                log.warn("充电桩状态更新失败，数据库返回0行受影响, deviceId: {}", deviceId);
                throw new RuntimeException("充电桩状态更新失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e; // 重新抛出业务异常
        } catch (Exception e) {
            log.error("更新充电桩状态失败, deviceId: {}, status: {}", deviceId, status, e);
            throw new RuntimeException("更新充电桩状态失败", e);
        }
    }

    @Override
    public PageResult<ChargingPile> getChargingPilesByPage(Integer currentPage, Integer pageSize, Long stationId, String status) {
        // 参数验证
        if (currentPage == null || currentPage <= 0) {
            currentPage = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10;
        }

        try {
            log.debug("分页查询充电桩, currentPage: {}, pageSize: {}, stationId: {}, status: {}", 
                     currentPage, pageSize, stationId, status);

            // 计算偏移量
            int offset = (currentPage - 1) * pageSize;

            // 查询分页数据
            List<ChargingPile> chargingPiles = chargingPileMapper.getChargingPilesByPage(offset, pageSize, stationId, status);

            // 查询总记录数
            long total = chargingPileMapper.countChargingPiles(stationId, status);

            // 计算总页数
            int totalPages = (int) Math.ceil((double) total / pageSize);
            
            // 构建分页结果
            PageResult<ChargingPile> pageResult = new PageResult<>();
            pageResult.setCurrentPage(currentPage);
            pageResult.setPageSize(pageSize);
            pageResult.setTotal(total);
            pageResult.setTotalPages(totalPages);
            pageResult.setList(chargingPiles);

            log.info("分页查询充电桩成功, currentPage: {}, pageSize: {}, total: {}", 
                    currentPage, pageSize, total);
            return pageResult;
        } catch (Exception e) {
            log.error("分页查询充电桩失败, currentPage: {}, pageSize: {}, stationId: {}, status: {}", 
                     currentPage, pageSize, stationId, status, e);
            throw new RuntimeException("分页查询充电桩失败", e);
        }
    }
}