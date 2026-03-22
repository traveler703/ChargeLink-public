package com.chargelink.chargelink.mapper;

import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.RegionalManager;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RegionalManagerMapper {

    List<RegionalManager> getAllRegionalManagers();

    RegionalManager getRegionalManagerById(Long adminId);

    RegionalManager getRegionalManagerByPhoneNumber(String phoneNumber);

    RegionalManager getRegionalManagerByEmployeeId(String employeeId);

    // 新增：根据邮箱查询
    RegionalManager getRegionalManagerByEmail(String email);

    List<RegionalManager> getRegionalManagersByZone(String managedZone);

    List<RegionalManager> getRegionalManagersByStatus(String accountStatus);

    List<RegionalManager> getRegionalManagersByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    List<RegionalManager> searchRegionalManagersByName(String name);

    int addRegionalManager(RegionalManager regionalManager);

    int updateRegionalManager(RegionalManager regionalManager);

    int deleteRegionalManager(Long adminId);

    int updateRegionalManagerStatus(@Param("adminId") Long adminId, @Param("accountStatus") String accountStatus);

    int updateRegionalManagerPassword(@Param("adminId") Long adminId, @Param("passwordHash") String passwordHash);

    int updateRegionalManagerZone(@Param("adminId") Long adminId, @Param("managedZone") String managedZone);

    // 新增：更新头像
    int updateRegionalManagerAvatar(@Param("adminId") Long adminId, @Param("avatar") String avatar);

    // 新增：更新邮箱
    int updateRegionalManagerEmail(@Param("adminId") Long adminId, @Param("email") String email);

    int updateLastLoginTime(@Param("adminId") Long adminId, @Param("lastLoginTime") LocalDateTime lastLoginTime);

    int countRegionalManagersByStatus(String accountStatus);

    boolean isPhoneNumberExists(@Param("phoneNumber") String phoneNumber, @Param("excludeAdminId") Long excludeAdminId);

    boolean isEmployeeIdExists(@Param("employeeId") String employeeId, @Param("excludeAdminId") Long excludeAdminId);

    // 新增：检查邮箱是否存在
    boolean isEmailExists(@Param("email") String email, @Param("excludeAdminId") Long excludeAdminId);

    boolean validateCredentials(@Param("phoneNumber") String phoneNumber, @Param("passwordHash") String passwordHash);

    // 新增：通过邮箱验证凭据
    boolean validateCredentialsByEmail(@Param("email") String email, @Param("passwordHash") String passwordHash);
}