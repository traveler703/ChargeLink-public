package com.chargelink.chargelink.service;

import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.Application;

public interface ApplicationService {

    List<Application> getAllApplications();

    Application getApplicationById(Long applicationId);

    List<Application> getApplicationsByStaffId(Long staffId);

    List<Application> getApplicationsByWorkOrderId(Long workOrderId);

    List<Application> getApplicationsByStatus(String status);

    List<Application> getApplicationsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<Application> getApplicationsByRelatedWorkOrder(Boolean isRelatedWorkOrder);

    int addApplication(Application application);

    int updateApplication(Application application);

    int deleteApplication(Long applicationId);

    int updateApplicationStatus(Long applicationId, String status);

    int countApplicationsByStaffId(Long staffId);

    int countApplicationsByStatus(String status);

    boolean existsApplication(Long applicationId);

    // 快速创建申请方法
    boolean createApplication(Long staffId, String description, String status, 
                            Boolean isRelatedWorkOrder, Long workOrderId);
}