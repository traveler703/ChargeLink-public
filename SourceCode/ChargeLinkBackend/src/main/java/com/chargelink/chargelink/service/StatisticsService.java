package com.chargelink.chargelink.service;

import com.chargelink.chargelink.DTO.OrderTrendDTO;
import com.chargelink.chargelink.DTO.PeakHourDTO;
import com.chargelink.chargelink.DTO.StationStatisticsDTO;

import java.util.List;

/**
 * 数据统计分析服务接口
 */
public interface StatisticsService {

    /**
     * 获取站点收入排行榜 TOP N
     * @param topN 排行数量
     * @param orderType 订单类型: recharge/swap/all
     * @return 站点收入排行列表
     */
    List<StationStatisticsDTO> getStationRevenueTop(int topN, String orderType);

    /**
     * 获取订单量趋势（按日期）
     * @param stationId 站点ID（可选，为空则统计全部）
     * @param startDate 开始日期 (yyyy-MM-dd)
     * @param endDate 结束日期 (yyyy-MM-dd)
     * @param orderType 订单类型: recharge/swap/all
     * @return 订单趋势列表
     */
    List<OrderTrendDTO> getOrderTrend(Long stationId, String startDate, String endDate, String orderType);

    /**
     * 获取站点利用率（用于热力图）
     * @param orderType 订单类型: recharge/swap/all
     * @return 站点统计列表（包含坐标和订单量）
     */
    List<StationStatisticsDTO> getStationUtilization(String orderType);

    /**
     * 获取高峰时段分析
     * @param stationId 站点ID（可选，为空则统计全部）
     * @param orderType 订单类型: recharge/swap/all
     * @return 各小时订单数量
     */
    List<PeakHourDTO> getPeakHourAnalysis(Long stationId, String orderType);
}
