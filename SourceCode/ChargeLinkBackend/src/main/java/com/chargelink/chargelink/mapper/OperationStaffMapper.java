package com.chargelink.chargelink.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.OperationStaff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OperationStaffMapper {
    
    List<OperationStaff> getAllOperationStaff();
    
    OperationStaff getOperationStaffById(Long staffId);
    
    OperationStaff getOperationStaffByPhoneNumber(String phoneNumber);
    
    OperationStaff getOperationStaffByEmployeeId(String employeeId);
    
    List<OperationStaff> getOperationStaffByZone(String assignedZone);
    
    List<OperationStaff> getOperationStaffByWorkStatus(String workStatus);
    
    List<OperationStaff> getOperationStaffByAccountStatus(String accountStatus);
    
    List<OperationStaff> getOperationStaffByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    List<OperationStaff> searchOperationStaffByName(String name);
    
    List<OperationStaff> getAvailableStaffInZone(String assignedZone);
    
    List<OperationStaff> getStaffNearLocation(@Param("latitude") BigDecimal latitude, @Param("longitude") BigDecimal longitude, @Param("radius") BigDecimal radius);
    
    int addOperationStaff(OperationStaff operationStaff);
    
    int updateOperationStaff(OperationStaff operationStaff);
    
    int deleteOperationStaff(Long staffId);
    
    int updateOperationStaffStatus(@Param("staffId") Long staffId, @Param("accountStatus") String accountStatus);
    
    int updateOperationStaffWorkStatus(@Param("staffId") Long staffId, @Param("workStatus") String workStatus);
    
    int updateOperationStaffPassword(@Param("staffId") Long staffId, @Param("passwordHash") String passwordHash);
    
    int updateOperationStaffZone(@Param("staffId") Long staffId, @Param("assignedZone") String assignedZone);
    
    int updateOperationStaffLocation(@Param("staffId") Long staffId, @Param("latitude") BigDecimal latitude, @Param("longitude") BigDecimal longitude);
    
    int updateLastLoginTime(@Param("staffId") Long staffId, @Param("lastLoginTime") LocalDateTime lastLoginTime);
    
    int countOperationStaffByStatus(String accountStatus);
    
    int countOperationStaffByWorkStatus(String workStatus);
    
    boolean isPhoneNumberExists(@Param("phoneNumber") String phoneNumber, @Param("excludeStaffId") Long excludeStaffId);
    
    boolean isEmployeeIdExists(@Param("employeeId") String employeeId, @Param("excludeStaffId") Long excludeStaffId);
    
    boolean validateCredentials(@Param("phoneNumber") String phoneNumber, @Param("passwordHash") String passwordHash);
}