package com.chargelink.chargelink.service;

import java.util.List;
import com.chargelink.chargelink.domain.BatterySwapCabinet;
import com.chargelink.chargelink.DTO.PageResult;

public interface BatterySwapCabinetService {

    List<BatterySwapCabinet> getAllBatterySwapCabinets();

    BatterySwapCabinet getBatterySwapCabinetById(Long deviceId);

    List<BatterySwapCabinet> getBatterySwapCabinetsByStationId(Long stationId);

    int addBatterySwapCabinet(BatterySwapCabinet batterySwapCabinet);

    int updateBatterySwapCabinet(BatterySwapCabinet batterySwapCabinet);

    int deleteBatterySwapCabinet(Long deviceId);
    
    int updateBatterySwapCabinetStatus(Long deviceId, String status);
    
    int updateAvailableSlots(Long deviceId, Integer availableSlots);
    
    /**
     * 分页获取换电柜列表
     * @param currentPage 当前页码（从1开始）
     * @param pageSize 每页大小
     * @param stationId 充电站ID（可选）
     * @param status 换电柜状态（可选）
     * @return 分页结果
     */
    PageResult<BatterySwapCabinet> getBatterySwapCabinetsByPage(Integer currentPage, Integer pageSize, Long stationId, String status);
}