package com.chargelink.chargelink.service;

import java.math.BigDecimal;
import java.util.List;
import com.chargelink.chargelink.domain.Battery;

public interface BatteryService {

    List<Battery> getAllBatteries();

    Battery getBatteryById(Long batteryId);

    List<Battery> getBatteriesByStatus(String status);

    List<Battery> getBatteriesByType(String batteryType);

    int addBattery(Battery battery);
    
    int addBatteryWithManager(Battery battery, Long managerId);
    
    boolean stockoutBatteryToCabinet(Long batteryId, Long slotId, Long operationStaffId);

    int updateBattery(Battery battery);

    int deleteBattery(Long batteryId);

    int updateBatteryStatus(Long batteryId, String status);

    int updateBatteryHealth(Long batteryId, BigDecimal healthPercentage);

    int incrementCycleCount(Long batteryId);

    int updateLastMaintenanceDate(Long batteryId);

    List<Battery> getBatteriesNeedMaintenance(BigDecimal healthThreshold);

    int countBatteriesByStatus(String status);

    boolean retireBatteryIfUnhealthy(Long batteryId, BigDecimal retireThreshold);

    // 添加分页查询方法
    List<Battery> getBatteriesByPage(int pageNum, int pageSize, Long batteryId, String batteryType, String status);

    // 添加统计方法
    int countBatteriesByCondition(Long batteryId, String batteryType, String status);

    // 用户从槽位取出电池
    com.chargelink.chargelink.domain.SwapOrder takeBatteryFromSlot(Long userId, Long slotId);

    // 用户将电池放回槽位
    com.chargelink.chargelink.domain.SwapOrder returnBatteryToSlot(Long userId, Long slotId, Long batteryId);

    // 支付换电订单
    boolean paySwapOrder(Long userId, Long orderId);
}