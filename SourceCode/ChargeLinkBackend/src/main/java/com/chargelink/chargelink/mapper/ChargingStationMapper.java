package com.chargelink.chargelink.mapper;

import java.util.List;
import com.chargelink.chargelink.domain.ChargingStation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ChargingStationMapper {
    
    List<ChargingStation> getAllChargingStations();
    
    ChargingStation getChargingStationById(Long stationId);
    
    ChargingStation getChargingStationByAddress(String locationAddress);
    
    int addChargingStation(ChargingStation chargingStation);
    
    int updateChargingStation(ChargingStation chargingStation);
    
    int deleteChargingStation(Long stationId);
    
    int updateChargingStationStatus(Long stationId, String status);
    
    /**
     * 分页获取充电站列表
     * @param offset 偏移量
     * @param limit 每页记录数
     * @param stationType 充电站类型（可选）
     * @param status 充电站状态（可选）
     * @return 充电站列表
     */
    List<ChargingStation> getChargingStationsByPage(@Param("offset") Integer offset, 
                                                   @Param("limit") Integer limit,
                                                   @Param("stationType") String stationType,
                                                   @Param("status") String status);
    
    /**
     * 统计充电站数量
     * @param stationType 充电站类型（可选）
     * @param status 充电站状态（可选）
     * @return 充电站数量
     */
    long countChargingStations(@Param("stationType") String stationType, 
                              @Param("status") String status);
    
    /**
     * 根据中心点坐标和半径查询附近的充电站
     * @param latitude 中心点纬度
     * @param longitude 中心点经度
     * @param radius 搜索半径（单位：公里）
     * @return 附近的充电站列表
     */
    List<ChargingStation> findNearbyStations(Double latitude, Double longitude, Double radius);
    
    /**
     * 搜索充电站，根据站名或地址进行相似度匹配
     * @param keyword 搜索关键词（可以是站名或地址）
     * @return 匹配的充电站列表
     */
    List<ChargingStation> searchChargingStations(String keyword);

    /**
     * 搜索充电站（用于下拉框，限制返回数量，支持站点名称和地址搜索）
     * @param keyword 搜索关键词（可以是站名或地址），可为空（返回所有站点）
     * @param limit 限制返回数量
     * @return 匹配的充电站列表（最多返回limit条）
     */
    List<ChargingStation> searchChargingStationsWithLimit(@Param("keyword") String keyword, @Param("limit") Integer limit);

    /**
     * 搜索充电站用于下拉框（限制返回10条）
     * 根据站名进行模糊匹配，用于下拉框选择
     * @param keyword 搜索关键词（站点名称）
     * @return 匹配的充电站列表（最多10条）
     */
    List<ChargingStation> searchStationsForSelect(@Param("keyword") String keyword);
}