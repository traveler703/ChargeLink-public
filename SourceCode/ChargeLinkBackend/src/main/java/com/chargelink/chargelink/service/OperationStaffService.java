package com.chargelink.chargelink.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import com.chargelink.chargelink.domain.OperationStaff;
import org.springframework.web.multipart.MultipartFile;

public interface OperationStaffService {

    List<OperationStaff> getAllOperationStaff();

    OperationStaff getOperationStaffById(Long staffId);

    OperationStaff getOperationStaffByPhoneNumber(String phoneNumber);

    OperationStaff getOperationStaffByEmployeeId(String employeeId);

    List<OperationStaff> getOperationStaffByZone(String assignedZone);

    List<OperationStaff> getOperationStaffByWorkStatus(String workStatus);

    List<OperationStaff> getOperationStaffByAccountStatus(String accountStatus);

    List<OperationStaff> getOperationStaffByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<OperationStaff> searchOperationStaffByName(String name);

    List<OperationStaff> getAvailableStaffInZone(String assignedZone);

    List<OperationStaff> getStaffNearLocation(BigDecimal latitude, BigDecimal longitude, BigDecimal radius);

    int addOperationStaff(OperationStaff operationStaff);

    int updateOperationStaff(OperationStaff operationStaff);

    int deleteOperationStaff(Long staffId);

    int updateOperationStaffStatus(Long staffId, String accountStatus);

    int updateOperationStaffWorkStatus(Long staffId, String workStatus);

    int updateOperationStaffPassword(Long staffId, String password);

    int updateOperationStaffZone(Long staffId, String assignedZone);

    int updateOperationStaffLocation(Long staffId, BigDecimal latitude, BigDecimal longitude);

    int updateLastLoginTime(Long staffId, LocalDateTime lastLoginTime);

    int countOperationStaffByStatus(String accountStatus);

    int countOperationStaffByWorkStatus(String workStatus);

    boolean isPhoneNumberExists(String phoneNumber, Long excludeStaffId);

    boolean isEmployeeIdExists(String employeeId, Long excludeStaffId);

    boolean validateCredentials(String phoneNumber, String password);

    boolean registerOperationStaff(String name, String phoneNumber, String password, String employeeId, String assignedZone);

    boolean loginOperationStaff(String phoneNumber, String password);

    OperationStaff findNearestAvailableStaff(BigDecimal latitude, BigDecimal longitude, String assignedZone);

    /**
     * Excel批量导入运维人员
     * @param file Excel文件
     * @return 导入结果，包含成功数量和失败详情
     */
    Map<String, Object> batchImportOperationStaff(MultipartFile file);

    /**
     * Excel导出运维人员
     * @param workStatus 工作状态过滤条件
     * @param accountStatus 账户状态过滤条件
     * @return Excel文件的字节数组
     */
    byte[] exportOperationStaffToExcel(String workStatus, String accountStatus);
}