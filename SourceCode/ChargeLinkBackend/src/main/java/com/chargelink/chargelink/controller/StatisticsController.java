package com.chargelink.chargelink.controller;

import com.chargelink.chargelink.DTO.OrderTrendDTO;
import com.chargelink.chargelink.DTO.PeakHourDTO;
import com.chargelink.chargelink.DTO.StationStatisticsDTO;
import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据统计分析控制器
 */
@Slf4j
@Tag(name = "数据统计", description = "站点数据分析相关接口")
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Operation(summary = "获取站点收入排行榜", description = "返回收入最高的站点列表")
    @GetMapping("/station-revenue-top")
    public CommonResult<?> getStationRevenueTop(
            @Parameter(description = "排行数量，默认10") @RequestParam(defaultValue = "10") int topN,
            @Parameter(description = "订单类型: recharge/swap/all，默认all") @RequestParam(defaultValue = "all") String orderType) {
        try {
            List<StationStatisticsDTO> result = statisticsService.getStationRevenueTop(topN, orderType);
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("获取站点收入排行失败", e);
            return CommonResult.error(500, "获取站点收入排行失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取订单量趋势", description = "按日期统计订单数量和收入趋势")
    @GetMapping("/order-trend")
    public CommonResult<?> getOrderTrend(
            @Parameter(description = "站点ID（可选，为空则统计全部）") @RequestParam(required = false) Long stationId,
            @Parameter(description = "开始日期 (yyyy-MM-dd)") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期 (yyyy-MM-dd)") @RequestParam(required = false) String endDate,
            @Parameter(description = "订单类型: recharge/swap/all，默认all") @RequestParam(defaultValue = "all") String orderType) {
        try {
            List<OrderTrendDTO> result = statisticsService.getOrderTrend(stationId, startDate, endDate, orderType);
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("获取订单趋势失败", e);
            return CommonResult.error(500, "获取订单趋势失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取站点利用率", description = "返回各站点订单量（用于热力图）")
    @GetMapping("/station-utilization")
    public CommonResult<?> getStationUtilization(
            @Parameter(description = "订单类型: recharge/swap/all，默认all") @RequestParam(defaultValue = "all") String orderType) {
        try {
            List<StationStatisticsDTO> result = statisticsService.getStationUtilization(orderType);
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("获取站点利用率失败", e);
            return CommonResult.error(500, "获取站点利用率失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取高峰时段分析", description = "统计各小时订单分布")
    @GetMapping("/peak-hours")
    public CommonResult<?> getPeakHourAnalysis(
            @Parameter(description = "站点ID（可选，为空则统计全部）") @RequestParam(required = false) Long stationId,
            @Parameter(description = "订单类型: recharge/swap/all，默认all") @RequestParam(defaultValue = "all") String orderType) {
        try {
            List<PeakHourDTO> result = statisticsService.getPeakHourAnalysis(stationId, orderType);
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("获取高峰时段分析失败", e);
            return CommonResult.error(500, "获取高峰时段分析失败: " + e.getMessage());
        }
    }
}
