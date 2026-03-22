package com.chargelink.chargelink.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.BatteryType;
import com.chargelink.chargelink.mapper.BatteryTypeMapper;
import com.chargelink.chargelink.service.BatteryTypeService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class BatteryTypeServiceImpl implements BatteryTypeService {

    @Autowired
    private BatteryTypeMapper batteryTypeMapper;

    @Override
    public List<BatteryType> getAllBatteryTypes() {
        try {
            log.debug("获取所有电池类型列表");
            List<BatteryType> batteryTypes = batteryTypeMapper.getAllBatteryTypes();
            log.info("成功获取 {} 个电池类型", batteryTypes.size());
            return batteryTypes;
        } catch (Exception e) {
            log.error("获取所有电池类型列表失败", e);
            throw new RuntimeException("获取电池类型列表失败", e);
        }
    }

    @Override
    public BatteryType getBatteryTypeById(Long id) {
        if (id == null || id <= 0) {
            log.warn("获取电池类型信息失败：电池类型ID无效, id: {}", id);
            throw new IllegalArgumentException("电池类型ID不能为空且必须大于0");
        }

        try {
            log.debug("根据ID获取电池类型信息, id: {}", id);
            BatteryType batteryType = batteryTypeMapper.getBatteryTypeById(id);
            if (batteryType == null) {
                log.warn("电池类型不存在, id: {}", id);
                throw new RuntimeException("电池类型不存在，id: " + id);
            }
            log.debug("成功获取电池类型信息, id: {}", id);
            return batteryType;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("根据ID获取电池类型信息失败, id: {}", id, e);
            throw new RuntimeException("获取电池类型信息失败", e);
        }
    }

    @Override
    @Transactional
    public int addBatteryType(BatteryType batteryType) {
        if (batteryType == null) {
            log.warn("添加电池类型失败：电池类型对象为空");
            throw new IllegalArgumentException("电池类型对象不能为空");
        }

        // 参数验证
        if (batteryType.getType() == null || batteryType.getType().trim().isEmpty()) {
            throw new IllegalArgumentException("电池类型名称不能为空");
        }

        // 检查类型是否已存在
        BatteryType existing = batteryTypeMapper.getBatteryTypeByType(batteryType.getType().trim());
        if (existing != null) {
            log.warn("电池类型已存在, type: {}", batteryType.getType());
            throw new RuntimeException("电池类型已存在：" + batteryType.getType());
        }

        try {
            log.debug("添加电池类型, type: {}", batteryType.getType());
            batteryType.setType(batteryType.getType().trim());
            int result = batteryTypeMapper.addBatteryType(batteryType);
            if (result > 0) {
                log.info("电池类型添加成功, type: {}", batteryType.getType());
            } else {
                log.warn("电池类型添加失败, type: {}", batteryType.getType());
                throw new RuntimeException("电池类型添加失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("添加电池类型失败, type: {}", batteryType.getType(), e);
            throw new RuntimeException("添加电池类型失败", e);
        }
    }

    @Override
    @Transactional
    public int deleteBatteryType(Long id) {
        if (id == null || id <= 0) {
            log.warn("删除电池类型失败：电池类型ID无效, id: {}", id);
            throw new IllegalArgumentException("电池类型ID不能为空且必须大于0");
        }

        // 检查电池类型是否存在
        BatteryType existing = batteryTypeMapper.getBatteryTypeById(id);
        if (existing == null) {
            log.warn("电池类型不存在，无法删除, id: {}", id);
            throw new RuntimeException("电池类型不存在，id: " + id);
        }

        try {
            log.debug("删除电池类型, id: {}, type: {}", id, existing.getType());
            int result = batteryTypeMapper.deleteBatteryType(id);
            if (result > 0) {
                log.info("电池类型删除成功, id: {}, type: {}", id, existing.getType());
            } else {
                log.warn("电池类型删除失败, id: {}", id);
                throw new RuntimeException("电池类型删除失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除电池类型失败, id: {}", id, e);
            throw new RuntimeException("删除电池类型失败", e);
        }
    }
}

