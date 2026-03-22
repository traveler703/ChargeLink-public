package com.chargelink.chargelink.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.Application;
import com.chargelink.chargelink.domain.OperationStaff;
import com.chargelink.chargelink.domain.WorkOrder;
import com.chargelink.chargelink.mapper.ApplicationMapper;
import com.chargelink.chargelink.mapper.OperationStaffMapper;
import com.chargelink.chargelink.mapper.WorkOrderMapper;
import com.chargelink.chargelink.service.ApplicationService;

@Slf4j
@Service
public class ApplicationServiceImpl implements ApplicationService {
    
    @Autowired
    private ApplicationMapper applicationMapper;

    @Autowired
    private OperationStaffMapper operationStaffMapper;

    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Override
    public List<Application> getAllApplications() {
        try {
            log.debug("获取所有申请列表");
            List<Application> applications = applicationMapper.getAllApplications();
            log.info("成功获取 {} 个申请", applications.size());
            return applications;
        } catch (Exception e) {
            log.error("获取所有申请列表失败", e);
            throw new RuntimeException("获取申请列表失败", e);
        }
    }

    @Override
    public Application getApplicationById(Long applicationId) {
        if (applicationId == null || applicationId <= 0) {
            log.warn("获取申请信息失败：申请ID无效, applicationId: {}", applicationId);
            throw new IllegalArgumentException("申请ID不能为空且必须大于0");
        }

        try {
            log.debug("根据ID获取申请信息, applicationId: {}", applicationId);
            Application application = applicationMapper.getApplicationById(applicationId);
            if (application == null) {
                log.warn("申请不存在, applicationId: {}", applicationId);
                throw new RuntimeException("申请不存在，applicationId: " + applicationId);
            }
            log.debug("成功获取申请信息, applicationId: {}", applicationId);
            return application;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("根据ID获取申请信息失败, applicationId: {}", applicationId, e);
            throw new RuntimeException("获取申请信息失败", e);
        }
    }

    @Override
    public List<Application> getApplicationsByStaffId(Long staffId) {
        if (staffId == null || staffId <= 0) {
            log.warn("获取运维人员申请失败：运维人员ID无效, staffId: {}", staffId);
            throw new IllegalArgumentException("运维人员ID不能为空且必须大于0");
        }

        try {
            log.debug("根据运维人员ID获取申请列表, staffId: {}", staffId);
            
            // 验证运维人员是否存在
            OperationStaff staff = operationStaffMapper.getOperationStaffById(staffId);
            if (staff == null) {
                log.warn("运维人员不存在, staffId: {}", staffId);
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }

            List<Application> applications = applicationMapper.getApplicationsByStaffId(staffId);
            log.info("成功获取运维人员 {} 的 {} 个申请", staffId, applications.size());
            return applications;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("根据运维人员ID获取申请列表失败, staffId: {}", staffId, e);
            throw new RuntimeException("获取运维人员申请列表失败", e);
        }
    }

    @Override
    public List<Application> getApplicationsByWorkOrderId(Long workOrderId) {
        if (workOrderId == null || workOrderId <= 0) {
            log.warn("获取工单相关申请失败：工单ID无效, workOrderId: {}", workOrderId);
            throw new IllegalArgumentException("工单ID不能为空且必须大于0");
        }

        try {
            log.debug("根据工单ID获取申请列表, workOrderId: {}", workOrderId);
            
            // 验证工单是否存在
            WorkOrder workOrder = workOrderMapper.getWorkOrderById(workOrderId);
            if (workOrder == null) {
                log.warn("工单不存在, workOrderId: {}", workOrderId);
                throw new RuntimeException("工单不存在，workOrderId: " + workOrderId);
            }

            List<Application> applications = applicationMapper.getApplicationsByWorkOrderId(workOrderId);
            log.info("成功获取工单 {} 的 {} 个相关申请", workOrderId, applications.size());
            return applications;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("根据工单ID获取申请列表失败, workOrderId: {}", workOrderId, e);
            throw new RuntimeException("获取工单相关申请列表失败", e);
        }
    }

    @Override
    public List<Application> getApplicationsByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            log.warn("根据状态获取申请失败：状态参数无效, status: {}", status);
            throw new IllegalArgumentException("状态参数不能为空");
        }

        try {
            log.debug("根据状态获取申请列表, status: {}", status);
            List<Application> applications = applicationMapper.getApplicationsByStatus(status);
            log.info("成功获取状态为 {} 的 {} 个申请", status, applications.size());
            return applications;
        } catch (Exception e) {
            log.error("根据状态获取申请列表失败, status: {}", status, e);
            throw new RuntimeException("根据状态获取申请列表失败", e);
        }
    }

    @Override
    public List<Application> getApplicationsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            log.warn("根据时间范围获取申请失败：时间参数无效");
            throw new IllegalArgumentException("开始时间和结束时间不能为空");
        }

        if (startTime.isAfter(endTime)) {
            log.warn("根据时间范围获取申请失败：开始时间不能晚于结束时间, startTime: {}, endTime: {}", startTime, endTime);
            throw new IllegalArgumentException("开始时间不能晚于结束时间");
        }

        try {
            log.debug("根据时间范围获取申请列表, startTime: {}, endTime: {}", startTime, endTime);
            List<Application> applications = applicationMapper.getApplicationsByTimeRange(startTime, endTime);
            log.info("成功获取时间范围 {} - {} 内的 {} 个申请", startTime, endTime, applications.size());
            return applications;
        } catch (Exception e) {
            log.error("根据时间范围获取申请列表失败, startTime: {}, endTime: {}", startTime, endTime, e);
            throw new RuntimeException("根据时间范围获取申请列表失败", e);
        }
    }

    @Override
    public List<Application> getApplicationsByRelatedWorkOrder(Boolean isRelatedWorkOrder) {
        if (isRelatedWorkOrder == null) {
            log.warn("根据关联工单状态获取申请失败：参数无效");
            throw new IllegalArgumentException("关联工单状态参数不能为空");
        }

        try {
            log.debug("根据关联工单状态获取申请列表, isRelatedWorkOrder: {}", isRelatedWorkOrder);
            List<Application> applications = applicationMapper.getApplicationsByRelatedWorkOrder(isRelatedWorkOrder);
            log.info("成功获取关联工单状态为 {} 的 {} 个申请", isRelatedWorkOrder, applications.size());
            return applications;
        } catch (Exception e) {
            log.error("根据关联工单状态获取申请列表失败, isRelatedWorkOrder: {}", isRelatedWorkOrder, e);
            throw new RuntimeException("根据关联工单状态获取申请列表失败", e);
        }
    }

    @Override
    @Transactional
    public int addApplication(Application application) {
        if (application == null) {
            log.warn("添加申请失败：申请对象为空");
            throw new IllegalArgumentException("申请对象不能为空");
        }

        // 参数验证
        if (application.getStaffId() == null) {
            throw new IllegalArgumentException("运维人员ID不能为空");
        }
        if (application.getDescription() == null || application.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("申请描述不能为空");
        }
        if (application.getStatus() == null) {
            throw new IllegalArgumentException("申请状态不能为空");
        }
        if (application.getIsRelatedWorkOrder() == null) {
            throw new IllegalArgumentException("关联工单状态不能为空");
        }

        try {
            log.debug("开始添加申请, staffId: {}, description: {}", 
                     application.getStaffId(), application.getDescription());

            // 验证运维人员是否存在
            OperationStaff staff = operationStaffMapper.getOperationStaffById(application.getStaffId());
            if (staff == null) {
                log.warn("添加申请失败：运维人员不存在, staffId: {}", application.getStaffId());
                throw new RuntimeException("运维人员不存在，staffId: " + application.getStaffId());
            }

            // 如果关联工单，验证工单是否存在
            if (application.getIsRelatedWorkOrder() && application.getWorkOrderId() != null) {
                WorkOrder workOrder = workOrderMapper.getWorkOrderById(application.getWorkOrderId());
                if (workOrder == null) {
                    log.warn("添加申请失败：关联工单不存在, workOrderId: {}", application.getWorkOrderId());
                    throw new RuntimeException("关联工单不存在，workOrderId: " + application.getWorkOrderId());
                }
            }

            // 设置申请时间
            if (application.getApplicationTime() == null) {
                application.setApplicationTime(LocalDateTime.now());
            }

            int result = applicationMapper.addApplication(application);
            if (result > 0) {
                log.info("申请添加成功, applicationId: {}, staffId: {}", 
                        application.getApplicationId(), application.getStaffId());
            } else {
                log.error("申请添加失败，数据库返回0行受影响");
                throw new RuntimeException("申请添加失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("添加申请失败, staffId: {}, description: {}", 
                     application.getStaffId(), application.getDescription(), e);
            throw new RuntimeException("添加申请失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public int updateApplication(Application application) {
        if (application == null) {
            log.warn("更新申请失败：申请对象为空");
            throw new IllegalArgumentException("申请对象不能为空");
        }

        if (application.getApplicationId() == null || application.getApplicationId() <= 0) {
            log.warn("更新申请失败：申请ID无效, applicationId: {}", application.getApplicationId());
            throw new IllegalArgumentException("申请ID不能为空且必须大于0");
        }

        try {
            log.debug("开始更新申请信息, applicationId: {}", application.getApplicationId());

            // 验证申请是否存在
            Application existingApplication = applicationMapper.getApplicationById(application.getApplicationId());
            if (existingApplication == null) {
                log.warn("更新申请失败：申请不存在, applicationId: {}", application.getApplicationId());
                throw new RuntimeException("申请不存在，applicationId: " + application.getApplicationId());
            }

            // 验证运维人员是否存在
            if (application.getStaffId() != null) {
                OperationStaff staff = operationStaffMapper.getOperationStaffById(application.getStaffId());
                if (staff == null) {
                    log.warn("更新申请失败：运维人员不存在, staffId: {}", application.getStaffId());
                    throw new RuntimeException("运维人员不存在，staffId: " + application.getStaffId());
                }
            }

            // 如果关联工单，验证工单是否存在
            if (application.getIsRelatedWorkOrder() != null && 
                application.getIsRelatedWorkOrder() && 
                application.getWorkOrderId() != null) {
                WorkOrder workOrder = workOrderMapper.getWorkOrderById(application.getWorkOrderId());
                if (workOrder == null) {
                    log.warn("更新申请失败：关联工单不存在, workOrderId: {}", application.getWorkOrderId());
                    throw new RuntimeException("关联工单不存在，workOrderId: " + application.getWorkOrderId());
                }
            }

            int result = applicationMapper.updateApplication(application);
            if (result > 0) {
                log.info("申请更新成功, applicationId: {}", application.getApplicationId());
            } else {
                log.warn("申请更新失败，数据库返回0行受影响, applicationId: {}", application.getApplicationId());
                throw new RuntimeException("申请更新失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新申请失败, applicationId: {}", application.getApplicationId(), e);
            throw new RuntimeException("更新申请失败", e);
        }
    }

    @Override
    @Transactional
    public int deleteApplication(Long applicationId) {
        if (applicationId == null || applicationId <= 0) {
            log.warn("删除申请失败：申请ID无效, applicationId: {}", applicationId);
            throw new IllegalArgumentException("申请ID不能为空且必须大于0");
        }

        try {
            log.debug("开始删除申请, applicationId: {}", applicationId);

            // 验证申请是否存在
            Application existingApplication = applicationMapper.getApplicationById(applicationId);
            if (existingApplication == null) {
                log.warn("删除申请失败：申请不存在, applicationId: {}", applicationId);
                throw new RuntimeException("申请不存在，applicationId: " + applicationId);
            }

            int result = applicationMapper.deleteApplication(applicationId);
            if (result > 0) {
                log.info("申请删除成功, applicationId: {}", applicationId);
            } else {
                log.warn("申请删除失败，数据库返回0行受影响, applicationId: {}", applicationId);
                throw new RuntimeException("申请删除失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除申请失败, applicationId: {}", applicationId, e);
            throw new RuntimeException("删除申请失败", e);
        }
    }

    @Override
    @Transactional
    public int updateApplicationStatus(Long applicationId, String status) {
        if (applicationId == null || applicationId <= 0) {
            log.warn("更新申请状态失败：申请ID无效, applicationId: {}", applicationId);
            throw new IllegalArgumentException("申请ID不能为空且必须大于0");
        }

        if (status == null || status.trim().isEmpty()) {
            log.warn("更新申请状态失败：状态参数无效, status: {}", status);
            throw new IllegalArgumentException("状态参数不能为空");
        }

        try {
            log.debug("开始更新申请状态, applicationId: {}, status: {}", applicationId, status);

            // 验证申请是否存在
            Application existingApplication = applicationMapper.getApplicationById(applicationId);
            if (existingApplication == null) {
                log.warn("更新申请状态失败：申请不存在, applicationId: {}", applicationId);
                throw new RuntimeException("申请不存在，applicationId: " + applicationId);
            }

            int result = applicationMapper.updateApplicationStatus(applicationId, status);
            if (result > 0) {
                log.info("申请状态更新成功, applicationId: {}, status: {}", applicationId, status);
            } else {
                log.warn("申请状态更新失败，数据库返回0行受影响, applicationId: {}", applicationId);
                throw new RuntimeException("申请状态更新失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新申请状态失败, applicationId: {}, status: {}", applicationId, status, e);
            throw new RuntimeException("更新申请状态失败", e);
        }
    }

    @Override
    public int countApplicationsByStaffId(Long staffId) {
        if (staffId == null || staffId <= 0) {
            throw new IllegalArgumentException("运维人员ID不能为空且必须大于0");
        }

        try {
            log.debug("统计运维人员申请数量, staffId: {}", staffId);
            int count = applicationMapper.countApplicationsByStaffId(staffId);
            log.debug("运维人员 {} 的申请数量: {}", staffId, count);
            return count;
        } catch (Exception e) {
            log.error("统计运维人员申请数量失败, staffId: {}", staffId, e);
            throw new RuntimeException("统计运维人员申请数量失败", e);
        }
    }

    @Override
    public int countApplicationsByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("状态参数不能为空");
        }

        try {
            log.debug("统计状态申请数量, status: {}", status);
            int count = applicationMapper.countApplicationsByStatus(status);
            log.debug("状态为 {} 的申请数量: {}", status, count);
            return count;
        } catch (Exception e) {
            log.error("统计状态申请数量失败, status: {}", status, e);
            throw new RuntimeException("统计状态申请数量失败", e);
        }
    }

    @Override
    public boolean existsApplication(Long applicationId) {
        if (applicationId == null || applicationId <= 0) {
            return false;
        }

        try {
            Application application = applicationMapper.getApplicationById(applicationId);
            return application != null;
        } catch (Exception e) {
            log.error("检查申请是否存在失败, applicationId: {}", applicationId, e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean createApplication(Long staffId, String description, String status, 
                                   Boolean isRelatedWorkOrder, Long workOrderId) {
        try {
            Application application = new Application();
            application.setStaffId(staffId);
            application.setDescription(description);
            application.setStatus(status != null ? status : "pending");
            application.setIsRelatedWorkOrder(isRelatedWorkOrder != null ? isRelatedWorkOrder : false);
            application.setWorkOrderId(workOrderId);
            application.setApplicationTime(LocalDateTime.now());

            int result = addApplication(application);
            return result > 0;
        } catch (Exception e) {
            log.error("快速创建申请失败, staffId: {}, description: {}", staffId, description, e);
            throw new RuntimeException("快速创建申请失败", e);
        }
    }
}