package com.chargelink.chargelink.mapper;

import java.util.List;
import com.chargelink.chargelink.domain.WorkOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface WorkOrderMapper {
    
    List<WorkOrder> getAllWorkOrders();
    
    WorkOrder getWorkOrderById(Long workOrderId);
    
    List<WorkOrder> getWorkOrdersByStatus(String status);
    
    int addWorkOrder(WorkOrder workOrder);
    
    int updateWorkOrder(WorkOrder workOrder);
    
    int deleteWorkOrder(Long workOrderId);
    
    int assignWorkOrder(@Param("workOrderId") Long workOrderId, @Param("staffId") Long staffId);
    
    int completeWorkOrder(@Param("workOrderId") Long workOrderId, @Param("resolutionDetails") String resolutionDetails);

    int countActiveWorkOrdersByStaffId(@Param("staffId") Long staffId);
    
    List<WorkOrder> getWorkOrdersByStaffId(@Param("staffId") Long staffId);
}
