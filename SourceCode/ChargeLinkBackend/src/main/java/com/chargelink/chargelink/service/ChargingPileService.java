package com.chargelink.chargelink.service;

import java.util.List;
import com.chargelink.chargelink.domain.ChargingPile;
import com.chargelink.chargelink.DTO.PageResult;

public interface ChargingPileService {

    List<ChargingPile> getAllChargingPiles();

    ChargingPile getChargingPileById(Long deviceId);

    List<ChargingPile> getChargingPilesByStationId(Long stationId);

    int addChargingPile(ChargingPile chargingPile);

    int updateChargingPile(ChargingPile chargingPile);

    int deleteChargingPile(Long deviceId);
    
    int updateChargingPileStatus(Long deviceId, String status);
    
    /**
     * 分页获取充电桩列表
     * @param currentPage 当前页码（从1开始）
     * @param pageSize 每页大小
     * @param stationId 充电站ID（可选）
     * @param status 充电桩状态（可选）
     * @return 分页结果
     */
    PageResult<ChargingPile> getChargingPilesByPage(Integer currentPage, Integer pageSize, Long stationId, String status);
}