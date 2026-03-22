package com.chargelink.chargelink.service;

import com.chargelink.chargelink.domain.WorkOrder;

/**
 * 工单调度服务接口
 * 负责基于距离和负载权重的智能派单逻辑
 */
public interface DispatchService {

    /**
     * 基于距离和负载权重派发工单给最合适的运维人员
     * 
     * 算法逻辑（参考 SDD 3.9.2）：
     * 1. 获取所有空闲且激活状态的运维人员
     * 2. 计算每个候选人与工单站点的距离
     * 3. 获取每个候选人当前的工单负载
     * 4. 综合评分 = 距离 + (负载 × 权重因子)
     * 5. 选择评分最低的运维人员
     * 
     * @param workOrder 待分配的工单
     * @return 最佳运维人员的 staffId，若无可用人员则返回 null
     */
    Long dispatchWorkOrder(WorkOrder workOrder);
}
