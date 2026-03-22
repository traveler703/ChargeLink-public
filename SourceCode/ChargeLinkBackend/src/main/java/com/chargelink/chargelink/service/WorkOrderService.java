package com.chargelink.chargelink.service;

import java.util.List;
import com.chargelink.chargelink.domain.WorkOrder;

public interface WorkOrderService {

    List<WorkOrder> list(String status);

    WorkOrder getById(Long id);

    void create(WorkOrder workOrder);

    void update(WorkOrder workOrder);

    void assign(Long id, Long staffId);

    void complete(Long id, String resolutionDetails);

    void delete(Long id);

    /**
     * Excel导出工单数据
     * @param status 工单状态过滤条件
     * @param startDate 开始时间过滤条件
     * @param endDate 结束时间过滤条件
     * @return Excel文件的字节数组
     */
    byte[] exportWorkOrdersToExcel(String status, String startDate, String endDate);

    /**
     * 根据维修人员ID获取所有工单
     * @param staffId 维修人员ID
     * @return 该维修人员的所有工单列表
     */
    List<WorkOrder> getWorkOrdersByStaffId(Long staffId);
}
