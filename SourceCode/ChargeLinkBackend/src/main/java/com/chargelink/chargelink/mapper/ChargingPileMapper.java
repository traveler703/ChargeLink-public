package com.chargelink.chargelink.mapper;

import java.math.BigDecimal;
import java.util.List;
import com.chargelink.chargelink.domain.ChargingPile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ChargingPileMapper {
    
    List<ChargingPile> getAllChargingPiles();
    
    ChargingPile getChargingPileById(Long deviceId);
    
    List<ChargingPile> getChargingPilesByStationId(Long stationId);
    
    int addChargingPile(ChargingPile chargingPile);
    
    int updateChargingPile(ChargingPile chargingPile);
    
    int deleteChargingPile(Long deviceId);
    
    int updateChargingPileStatus(Long deviceId, String status);

    int updateChargingPileQrcode(Long deviceId, String qrcode);

    /**
     * 累加充电桩的累计使用时长
     * @param deviceId 充电桩ID
     * @param hours 要累加的小时数
     * @return 受影响的行数
     */
    int addCumulativeUsageHours(@Param("deviceId") Long deviceId, @Param("hours") BigDecimal hours);
    
    /**
     * 分页查询充电桩
     * @param offset 偏移量
     * @param limit 每页数量
     * @param stationId 充电站ID（可选）
     * @param status 充电桩状态（可选）
     * @return 充电桩列表
     */
    List<ChargingPile> getChargingPilesByPage(@Param("offset") int offset, 
                                              @Param("limit") int limit,
                                              @Param("stationId") Long stationId,
                                              @Param("status") String status);
    
    /**
     * 统计充电桩总数
     * @param stationId 充电站ID（可选）
     * @param status 充电桩状态（可选）
     * @return 充电桩总数
     */
    Long countChargingPiles(@Param("stationId") Long stationId, 
                           @Param("status") String status);
}