package com.chargelink.chargelink.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.chargelink.chargelink.Util.GeoUtils;
import com.chargelink.chargelink.domain.ChargingStation;
import com.chargelink.chargelink.domain.OperationStaff;
import com.chargelink.chargelink.domain.WorkOrder;
import com.chargelink.chargelink.mapper.ChargingStationMapper;
import com.chargelink.chargelink.mapper.OperationStaffMapper;
import com.chargelink.chargelink.mapper.WorkOrderMapper;
import com.chargelink.chargelink.service.DispatchService;

/**
 * 工单调度服务实现类
 * 实现基于距离和负载权重的智能派单算法（SDD 3.9.2）
 */
@Service
public class DispatchServiceImpl implements DispatchService {

    private static final Logger log = LoggerFactory.getLogger(DispatchServiceImpl.class);

    // 权重因子：1km 约等于 0.5 个工单的权重
    private static final double DISTANCE_WEIGHT_FACTOR = 0.5;
    
    // 最大评分（无穷大）
    private static final double INFINITY = Double.MAX_VALUE;

    @Autowired
    private OperationStaffMapper operationStaffMapper;

    @Autowired
    private ChargingStationMapper chargingStationMapper;

    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Override
    public Long dispatchWorkOrder(WorkOrder workOrder) {
        if (workOrder == null) {
            log.warn("派单失败：工单信息为空");
            return null;
        }

        log.info("开始智能派单, workOrderId: {}, stationId: {}", 
                workOrder.getWorkOrderId(), workOrder.getStationId());

        // 1. 获取工单关联站点的位置信息
        double[] stationLocation = getStationLocation(workOrder.getStationId());
        
        // 2. 获取候选运维人员列表（状态空闲 + 账户激活）
        List<OperationStaff> candidates = getAvailableCandidates();
        
        if (candidates.isEmpty()) {
            log.warn("无可用运维人员，请手动处理，工单ID: {}", workOrder.getWorkOrderId());
            alarmAdmin("无可用运维人员，工单 " + workOrder.getWorkOrderId() + " 需手动处理");
            return null;
        }

        // 3. 计算每个候选人的综合评分，选择最优
        OperationStaff bestCandidate = null;
        double minScore = INFINITY;
        double bestDistance = 0;
        int bestWorkload = 0;

        for (OperationStaff person : candidates) {
            // 因子A: 距离
            double distance = calculateDistanceToStation(person, stationLocation);
            
            // 因子B: 当前持有工单数（负载）
            int workload = workOrderMapper.countActiveWorkOrdersByStaffId(person.getStaffId());
            
            // 综合评分: 距离优先，兼顾负载
            double score = distance + (workload * DISTANCE_WEIGHT_FACTOR);
            
            log.debug("候选人评估 - staffId: {}, 距离: {}km, 负载: {}, 综合评分: {}",
                    person.getStaffId(), String.format("%.2f", distance), workload, String.format("%.2f", score));

            if (score < minScore) {
                minScore = score;
                bestCandidate = person;
                bestDistance = distance;
                bestWorkload = workload;
            }
        }

        // 4. 返回最佳候选人
        if (bestCandidate != null) {
            log.info("派单决策 - 工单ID: {}, 最佳人选: {} (距离: {}km, 负载: {}, 评分: {})",
                    workOrder.getWorkOrderId(), bestCandidate.getStaffId(), 
                    String.format("%.2f", bestDistance), bestWorkload, String.format("%.2f", minScore));
            return bestCandidate.getStaffId();
        }

        log.warn("派单失败：无法确定最佳候选人，工单ID: {}", workOrder.getWorkOrderId());
        return null;
    }

    /**
     * 获取站点位置坐标
     */
    private double[] getStationLocation(Long stationId) {
        if (stationId == null) {
            log.warn("工单未关联站点，无法获取位置信息");
            return null;
        }

        ChargingStation station = chargingStationMapper.getChargingStationById(stationId);
        if (station == null) {
            log.warn("站点不存在, stationId: {}", stationId);
            return null;
        }

        double[] location = GeoUtils.parseGpsCoordinates(station.getGpsCoordinates());
        if (location == null) {
            log.warn("站点GPS坐标解析失败, stationId: {}, gpsCoordinates: {}", 
                    stationId, station.getGpsCoordinates());
        }
        return location;
    }

    /**
     * 获取可用的运维人员候选列表
     * 筛选条件：工作状态为空闲(available)，账户状态为激活(active)
     */
    private List<OperationStaff> getAvailableCandidates() {
        List<OperationStaff> availableStaff = operationStaffMapper.getOperationStaffByWorkStatus("available");
        
        if (availableStaff == null || availableStaff.isEmpty()) {
            log.warn("当前没有空闲状态的运维人员");
            return new ArrayList<>();
        }

        List<OperationStaff> candidates = new ArrayList<>();
        for (OperationStaff staff : availableStaff) {
            if (staff != null && "active".equalsIgnoreCase(staff.getAccountStatus())) {
                candidates.add(staff);
            }
        }

        log.info("获取候选运维人员 - 空闲人数: {}, 激活且空闲人数: {}", 
                availableStaff.size(), candidates.size());
        return candidates;
    }

    /**
     * 计算运维人员到站点的距离
     */
    private double calculateDistanceToStation(OperationStaff person, double[] stationLocation) {
        // 如果站点位置为空，按距离无穷大处理（仅考虑负载）
        if (stationLocation == null) {
            return 0; // 站点位置不可用时，不计入距离分
        }

        // 如果人员位置为空，返回较大距离值
        if (person.getCurrentLatitude() == null || person.getCurrentLongitude() == null) {
            log.debug("运维人员位置信息缺失, staffId: {}", person.getStaffId());
            return 20.0; // 默认20公里作为惩罚
        }

        return GeoUtils.calculateDistance(
                stationLocation[0], stationLocation[1],
                person.getCurrentLatitude().doubleValue(),
                person.getCurrentLongitude().doubleValue()
        );
    }

    /**
     * 触发管理员告警
     * TODO: 实现实际的告警机制（如推送通知、邮件等）
     */
    private void alarmAdmin(String message) {
        log.error("【派单告警】{}", message);
        // 此处可扩展：发送邮件、推送通知、写入告警表等
    }
}
