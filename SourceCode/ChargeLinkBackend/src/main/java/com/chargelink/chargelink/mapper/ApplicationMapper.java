package com.chargelink.chargelink.mapper;

import java.util.List;
import java.time.LocalDateTime;
import com.chargelink.chargelink.domain.Application;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ApplicationMapper {
    
    List<Application> getAllApplications();
    
    Application getApplicationById(Long applicationId);
    
    List<Application> getApplicationsByStaffId(Long staffId);
    
    List<Application> getApplicationsByWorkOrderId(Long workOrderId);
    
    List<Application> getApplicationsByStatus(String status);
    
    List<Application> getApplicationsByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime);
    
    List<Application> getApplicationsByRelatedWorkOrder(Boolean isRelatedWorkOrder);
    
    int addApplication(Application application);
    
    int updateApplication(Application application);
    
    int deleteApplication(Long applicationId);
    
    int updateApplicationStatus(@Param("applicationId") Long applicationId, 
                              @Param("status") String status);
    
    int countApplicationsByStaffId(Long staffId);
    
    int countApplicationsByStatus(String status);
}