package com.chargelink.chargelink.mapper;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.chargelink.chargelink.domain.Battery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BatteryMapper {

    List<Battery> getAllBatteries();

    Battery getBatteryById(Long batteryId);

    List<Battery> getBatteriesByStatus(String status);

    List<Battery> getBatteriesByType(String batteryType);

    int addBattery(Battery battery);

    int updateBattery(Battery battery);

    int deleteBattery(Long batteryId);

    int updateBatteryStatus(@Param("batteryId") Long batteryId, @Param("status") String status);

    int updateBatteryHealth(@Param("batteryId") Long batteryId, @Param("healthPercentage") BigDecimal healthPercentage);

    int incrementCycleCount(@Param("batteryId") Long batteryId);

    int updateLastMaintenanceDate(@Param("batteryId") Long batteryId,
            @Param("maintenanceDate") LocalDateTime maintenanceDate);

    List<Battery> getBatteriesNeedMaintenance(@Param("healthThreshold") BigDecimal healthThreshold);

    int countBatteriesByStatus(String status);

    // 添加分页查询方法
    List<Battery> getBatteriesByPage(@Param("offset") int offset,
            @Param("pageSize") int pageSize,
            @Param("batteryId") Long batteryId,
            @Param("batteryType") String batteryType,
            @Param("status") String status);

    // 添加统计方法
    int countBatteriesByCondition(@Param("batteryId") Long batteryId,
            @Param("batteryType") String batteryType,
            @Param("status") String status);
}