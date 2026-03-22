package com.chargelink.chargelink.service.impl;

import com.chargelink.chargelink.DTO.OrderTrendDTO;
import com.chargelink.chargelink.DTO.PeakHourDTO;
import com.chargelink.chargelink.DTO.StationStatisticsDTO;
import com.chargelink.chargelink.domain.*;
import com.chargelink.chargelink.mapper.*;
import com.chargelink.chargelink.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计分析服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    private static final Logger log = LoggerFactory.getLogger(StatisticsServiceImpl.class);

    @Autowired
    private RechargeOrderMapper rechargeOrderMapper;

    @Autowired
    private SwapOrderMapper swapOrderMapper;

    @Autowired
    private ChargingPileMapper chargingPileMapper;

    @Autowired
    private BatterySwapCabinetMapper batterySwapCabinetMapper;

    @Autowired
    private ChargingStationMapper chargingStationMapper;

    @Override
    public List<StationStatisticsDTO> getStationRevenueTop(int topN, String orderType) {
        log.info("获取站点收入排行榜 TOP {}, orderType: {}", topN, orderType);
        
        List<ChargingStation> stations = chargingStationMapper.getAllChargingStations();
        List<StationStatisticsDTO> result = new ArrayList<>();
        
        for (ChargingStation station : stations) {
            BigDecimal totalRevenue = BigDecimal.ZERO;
            long orderCount = 0;
            
            // 充电订单统计
            if (!"swap".equals(orderType)) {
                List<ChargingPile> piles = chargingPileMapper.getChargingPilesByStationId(station.getStationId());
                for (ChargingPile pile : piles) {
                    BigDecimal pileRevenue = rechargeOrderMapper.getTotalAmountByPile(pile.getDeviceId());
                    int pileOrderCount = rechargeOrderMapper.getRechargeCountByPile(pile.getDeviceId());
                    if (pileRevenue != null) {
                        totalRevenue = totalRevenue.add(pileRevenue);
                    }
                    orderCount += pileOrderCount;
                }
            }
            
            // 换电订单统计
            if (!"recharge".equals(orderType)) {
                List<BatterySwapCabinet> cabinets = batterySwapCabinetMapper.getBatterySwapCabinetsByStationId(station.getStationId());
                for (BatterySwapCabinet cabinet : cabinets) {
                    // 换电订单通过柜子的槽位关联电池，这里简化处理
                    // 实际需要通过slot找到电池，再统计换电订单
                    // 目前换电订单没有直接的站点关联，暂时跳过
                }
            }
            
            StationStatisticsDTO dto = new StationStatisticsDTO();
            dto.setStationId(station.getStationId());
            dto.setStationName(station.getStationName());
            dto.setTotalRevenue(totalRevenue);
            dto.setOrderCount(orderCount);
            dto.setGpsCoordinates(station.getGpsCoordinates());
            result.add(dto);
        }
        
        result.sort((a, b) -> b.getTotalRevenue().compareTo(a.getTotalRevenue()));
        if (result.size() > topN) {
            result = result.subList(0, topN);
        }
        
        return result;
    }

    @Override
    public List<OrderTrendDTO> getOrderTrend(Long stationId, String startDate, String endDate, String orderType) {
        log.info("获取订单趋势, stationId: {}, startDate: {}, endDate: {}, orderType: {}", stationId, startDate, endDate, orderType);
        
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        
        // 获取对应的充电桩ID列表
        Set<Long> pileIds = new HashSet<>();
        if (stationId != null) {
            List<ChargingPile> piles = chargingPileMapper.getChargingPilesByStationId(stationId);
            pileIds = piles.stream().map(ChargingPile::getDeviceId).collect(Collectors.toSet());
        }
        
        Map<String, OrderTrendDTO> trendMap = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            String dateStr = date.format(formatter);
            trendMap.put(dateStr, new OrderTrendDTO(dateStr, 0L, BigDecimal.ZERO));
        }
        
        // 充电订单统计
        if (!"swap".equals(orderType)) {
            List<RechargeOrder> rechargeOrders = rechargeOrderMapper.getRechargeOrdersByStatus("completed");
            for (RechargeOrder order : rechargeOrders) {
                if (order.getStartTime() == null) continue;
                LocalDate orderDate = order.getStartTime().toLocalDate();
                if (orderDate.isBefore(start) || orderDate.isAfter(end)) continue;
                if (stationId != null && !pileIds.contains(order.getPileId())) continue;
                
                String dateStr = orderDate.format(formatter);
                OrderTrendDTO dto = trendMap.get(dateStr);
                if (dto != null) {
                    dto.setOrderCount(dto.getOrderCount() + 1);
                    if (order.getTotalAmount() != null) {
                        dto.setTotalRevenue(dto.getTotalRevenue().add(order.getTotalAmount()));
                    }
                }
            }
        }
        
        // 换电订单统计
        if (!"recharge".equals(orderType)) {
            List<SwapOrder> swapOrders = swapOrderMapper.getSwapOrdersByStatus("completed");
            for (SwapOrder order : swapOrders) {
                if (order.getStartTime() == null) continue;
                LocalDate orderDate = order.getStartTime().toLocalDate();
                if (orderDate.isBefore(start) || orderDate.isAfter(end)) continue;
                
                String dateStr = orderDate.format(formatter);
                OrderTrendDTO dto = trendMap.get(dateStr);
                if (dto != null) {
                    dto.setOrderCount(dto.getOrderCount() + 1);
                    if (order.getTotalAmount() != null) {
                        dto.setTotalRevenue(dto.getTotalRevenue().add(order.getTotalAmount()));
                    }
                }
            }
        }
        
        return new ArrayList<>(trendMap.values());
    }

    @Override
    public List<StationStatisticsDTO> getStationUtilization(String orderType) {
        log.info("获取站点利用率, orderType: {}", orderType);
        
        List<ChargingStation> stations = chargingStationMapper.getAllChargingStations();
        List<StationStatisticsDTO> result = new ArrayList<>();
        
        for (ChargingStation station : stations) {
            long orderCount = 0;
            
            if (!"swap".equals(orderType)) {
                List<ChargingPile> piles = chargingPileMapper.getChargingPilesByStationId(station.getStationId());
                for (ChargingPile pile : piles) {
                    orderCount += rechargeOrderMapper.getRechargeCountByPile(pile.getDeviceId());
                }
            }
            
            StationStatisticsDTO dto = new StationStatisticsDTO();
            dto.setStationId(station.getStationId());
            dto.setStationName(station.getStationName());
            dto.setOrderCount(orderCount);
            dto.setGpsCoordinates(station.getGpsCoordinates());
            result.add(dto);
        }
        
        return result;
    }

    @Override
    public List<PeakHourDTO> getPeakHourAnalysis(Long stationId, String orderType) {
        log.info("获取高峰时段分析, stationId: {}, orderType: {}", stationId, orderType);
        
        Set<Long> pileIds = new HashSet<>();
        if (stationId != null) {
            List<ChargingPile> piles = chargingPileMapper.getChargingPilesByStationId(stationId);
            pileIds = piles.stream().map(ChargingPile::getDeviceId).collect(Collectors.toSet());
        }
        
        Map<Integer, Long> hourCountMap = new LinkedHashMap<>();
        for (int i = 0; i < 24; i++) {
            hourCountMap.put(i, 0L);
        }
        
        // 充电订单
        if (!"swap".equals(orderType)) {
            List<RechargeOrder> rechargeOrders = rechargeOrderMapper.getRechargeOrdersByStatus("completed");
            for (RechargeOrder order : rechargeOrders) {
                if (order.getStartTime() == null) continue;
                if (stationId != null && !pileIds.contains(order.getPileId())) continue;
                int hour = order.getStartTime().getHour();
                hourCountMap.put(hour, hourCountMap.get(hour) + 1);
            }
        }
        
        // 换电订单
        if (!"recharge".equals(orderType)) {
            List<SwapOrder> swapOrders = swapOrderMapper.getSwapOrdersByStatus("completed");
            for (SwapOrder order : swapOrders) {
                if (order.getStartTime() == null) continue;
                int hour = order.getStartTime().getHour();
                hourCountMap.put(hour, hourCountMap.get(hour) + 1);
            }
        }
        
        List<PeakHourDTO> result = new ArrayList<>();
        for (Map.Entry<Integer, Long> entry : hourCountMap.entrySet()) {
            result.add(new PeakHourDTO(entry.getKey(), entry.getValue()));
        }
        
        return result;
    }
}
