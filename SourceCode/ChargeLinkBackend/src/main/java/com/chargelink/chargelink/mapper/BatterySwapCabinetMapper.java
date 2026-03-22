package com.chargelink.chargelink.mapper;

import java.util.List;
import com.chargelink.chargelink.domain.BatterySwapCabinet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BatterySwapCabinetMapper {
    
    List<BatterySwapCabinet> getAllBatterySwapCabinets();
    
    BatterySwapCabinet getBatterySwapCabinetById(Long deviceId);
    
    List<BatterySwapCabinet> getBatterySwapCabinetsByStationId(Long stationId);
    
    int addBatterySwapCabinet(BatterySwapCabinet batterySwapCabinet);
    
    int updateBatterySwapCabinet(BatterySwapCabinet batterySwapCabinet);
    
    int deleteBatterySwapCabinet(Long deviceId);
    
    int updateBatterySwapCabinetStatus(@Param("deviceId") Long deviceId, @Param("status") String status);
    
    int updateAvailableSlots(@Param("deviceId") Long deviceId, @Param("availableSlots") Integer availableSlots);

    int updateBatterySwapCabinetQrcode(@Param("deviceId") Long deviceId, @Param("qrcode") String qrcode);
    
    /**
     * 分页查询换电柜
     * @param offset 偏移量
     * @param limit 每页数量
     * @param stationId 充电站ID（可选）
     * @param status 换电柜状态（可选）
     * @return 换电柜列表
     */
    List<BatterySwapCabinet> getBatterySwapCabinetsByPage(@Param("offset") int offset, 
                                                          @Param("limit") int limit,
                                                          @Param("stationId") Long stationId,
                                                          @Param("status") String status);
    
    /**
     * 统计换电柜总数
     * @param stationId 充电站ID（可选）
     * @param status 换电柜状态（可选）
     * @return 换电柜总数
     */
    Long countBatterySwapCabinets(@Param("stationId") Long stationId, 
                                 @Param("status") String status);
}