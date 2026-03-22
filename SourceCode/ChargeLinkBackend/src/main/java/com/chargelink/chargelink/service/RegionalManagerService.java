package com.chargelink.chargelink.service;

import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.RegionalManager;

public interface RegionalManagerService {

    List<RegionalManager> getAllRegionalManagers();

    RegionalManager getRegionalManagerById(Long adminId);

    RegionalManager getRegionalManagerByPhoneNumber(String phoneNumber);

    RegionalManager getRegionalManagerByEmployeeId(String employeeId);

    // 新增：根据邮箱查询区域管理员
    RegionalManager getRegionalManagerByEmail(String email);

    List<RegionalManager> getRegionalManagersByZone(String managedZone);

    List<RegionalManager> getRegionalManagersByStatus(String accountStatus);

    List<RegionalManager> getRegionalManagersByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<RegionalManager> searchRegionalManagersByName(String name);

    int addRegionalManager(RegionalManager regionalManager);

    int updateRegionalManager(RegionalManager regionalManager);

    int deleteRegionalManager(Long adminId);

    int updateRegionalManagerStatus(Long adminId, String accountStatus);

    int updateRegionalManagerPassword(Long adminId, String password);

    int updateRegionalManagerZone(Long adminId, String managedZone);

    // 新增：更新区域管理员头像
    int updateRegionalManagerAvatar(Long adminId, String avatar);

    // 新增：更新区域管理员邮箱
    int updateRegionalManagerEmail(Long adminId, String email);

    int updateLastLoginTime(Long adminId, LocalDateTime lastLoginTime);

    int countRegionalManagersByStatus(String accountStatus);

    boolean isPhoneNumberExists(String phoneNumber, Long excludeAdminId);

    boolean isEmployeeIdExists(String employeeId, Long excludeAdminId);

    // 新增：检查邮箱是否存在
    boolean isEmailExists(String email, Long excludeAdminId);

    boolean validateCredentials(String phoneNumber, String password);


    boolean registerRegionalManager(String name, String phoneNumber, String password, String employeeId, String managedZone);


    boolean loginRegionalManager(String phoneNumber, String password);

}