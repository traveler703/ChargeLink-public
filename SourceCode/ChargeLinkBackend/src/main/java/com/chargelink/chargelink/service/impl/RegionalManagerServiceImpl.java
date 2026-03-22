package com.chargelink.chargelink.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import com.chargelink.chargelink.domain.RegionalManager;
import com.chargelink.chargelink.mapper.RegionalManagerMapper;
import com.chargelink.chargelink.service.RegionalManagerService;

@Slf4j
@Service
public class RegionalManagerServiceImpl implements RegionalManagerService {
    
    @Autowired
    private RegionalManagerMapper regionalManagerMapper;

    @Override
    public List<RegionalManager> getAllRegionalManagers() {
        try {
            log.info("获取所有区域管理员");
            return regionalManagerMapper.getAllRegionalManagers();
        } catch (Exception e) {
            log.error("获取区域管理员列表失败", e);
            throw new RuntimeException("获取区域管理员列表失败: " + e.getMessage());
        }
    }

    @Override
    public RegionalManager getRegionalManagerById(Long adminId) {
        try {
            log.info("根据ID获取区域管理员, adminId: {}", adminId);
            if (adminId == null || adminId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            
            RegionalManager regionalManager = regionalManagerMapper.getRegionalManagerById(adminId);
            if (regionalManager == null) {
                throw new RuntimeException("区域管理员不存在，adminId: " + adminId);
            }
            return regionalManager;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取区域管理员失败, adminId: {}", adminId, e);
            throw new RuntimeException("获取区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    public RegionalManager getRegionalManagerByPhoneNumber(String phoneNumber) {
        try {
            log.info("根据手机号获取区域管理员, phoneNumber: {}", phoneNumber);
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            
            RegionalManager regionalManager = regionalManagerMapper.getRegionalManagerByPhoneNumber(phoneNumber);
            if (regionalManager == null) {
                throw new RuntimeException("区域管理员不存在，phoneNumber: " + phoneNumber);
            }
            return regionalManager;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取区域管理员失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("获取区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    public RegionalManager getRegionalManagerByEmployeeId(String employeeId) {
        try {
            log.info("根据员工ID获取区域管理员, employeeId: {}", employeeId);
            if (employeeId == null || employeeId.trim().isEmpty()) {
                throw new IllegalArgumentException("员工ID不能为空");
            }
            
            RegionalManager regionalManager = regionalManagerMapper.getRegionalManagerByEmployeeId(employeeId);
            if (regionalManager == null) {
                throw new RuntimeException("区域管理员不存在，employeeId: " + employeeId);
            }
            return regionalManager;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取区域管理员失败, employeeId: {}", employeeId, e);
            throw new RuntimeException("获取区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    public List<RegionalManager> getRegionalManagersByZone(String managedZone) {
        try {
            log.info("根据管理区域获取区域管理员, managedZone: {}", managedZone);
            if (managedZone == null || managedZone.trim().isEmpty()) {
                throw new IllegalArgumentException("管理区域不能为空");
            }
            
            return regionalManagerMapper.getRegionalManagersByZone(managedZone);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据管理区域获取区域管理员失败, managedZone: {}", managedZone, e);
            throw new RuntimeException("获取区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    public List<RegionalManager> getRegionalManagersByStatus(String accountStatus) {
        try {
            log.info("根据账户状态获取区域管理员, accountStatus: {}", accountStatus);
            if (accountStatus == null || accountStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("账户状态不能为空");
            }
            
            return regionalManagerMapper.getRegionalManagersByStatus(accountStatus);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据账户状态获取区域管理员失败, accountStatus: {}", accountStatus, e);
            throw new RuntimeException("获取区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    public List<RegionalManager> getRegionalManagersByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("根据时间范围获取区域管理员, startTime: {}, endTime: {}", startTime, endTime);
            if (startTime == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endTime == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startTime.isAfter(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }
            
            return regionalManagerMapper.getRegionalManagersByTimeRange(startTime, endTime);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据时间范围获取区域管理员失败, startTime: {}, endTime: {}", startTime, endTime, e);
            throw new RuntimeException("获取区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    public List<RegionalManager> searchRegionalManagersByName(String name) {
        try {
            log.info("根据姓名搜索区域管理员, name: {}", name);
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("姓名不能为空");
            }
            
            return regionalManagerMapper.searchRegionalManagersByName(name);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("搜索区域管理员失败, name: {}", name, e);
            throw new RuntimeException("搜索区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addRegionalManager(RegionalManager regionalManager) {
        try {
            log.info("添加区域管理员, name: {}, phoneNumber: {}", 
                    regionalManager.getName(), regionalManager.getPhoneNumber());
            
            // 参数验证
            validateRegionalManager(regionalManager);
            
            // 验证手机号是否已存在
            if (regionalManagerMapper.isPhoneNumberExists(regionalManager.getPhoneNumber(), null)) {
                throw new RuntimeException("手机号已存在: " + regionalManager.getPhoneNumber());
            }
            
            // 验证员工ID是否已存在
            if (regionalManager.getEmployeeId() != null && 
                regionalManagerMapper.isEmployeeIdExists(regionalManager.getEmployeeId(), null)) {
                throw new RuntimeException("员工ID已存在: " + regionalManager.getEmployeeId());
            }
            
            // 设置默认值
            if (regionalManager.getAccountStatus() == null) {
                regionalManager.setAccountStatus("active");
            }
            
            // 密码加密
            if (regionalManager.getPasswordHash() != null) {
                String encryptedPassword = encryptPassword(regionalManager.getPasswordHash());
                regionalManager.setPasswordHash(encryptedPassword);
            }
            
            int result = regionalManagerMapper.addRegionalManager(regionalManager);
            log.info("区域管理员添加成功, adminId: {}", regionalManager.getAdminId());
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("管理员参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加区域管理员失败: {}", regionalManager, e);
            throw new RuntimeException("添加区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateRegionalManager(RegionalManager regionalManager) {
        try {
            log.info("更新区域管理员, adminId: {}", regionalManager.getAdminId());
            
            // 参数验证
            validateRegionalManager(regionalManager);
            
            // 验证管理员是否存在
            RegionalManager existing = regionalManagerMapper.getRegionalManagerById(regionalManager.getAdminId());
            if (existing == null) {
                throw new RuntimeException("区域管理员不存在，adminId: " + regionalManager.getAdminId());
            }
            
            // 验证手机号是否已存在（排除当前管理员）
            if (regionalManagerMapper.isPhoneNumberExists(regionalManager.getPhoneNumber(), regionalManager.getAdminId())) {
                throw new RuntimeException("手机号已存在: " + regionalManager.getPhoneNumber());
            }
            
            // 验证员工ID是否已存在（排除当前管理员）
            if (regionalManager.getEmployeeId() != null && 
                regionalManagerMapper.isEmployeeIdExists(regionalManager.getEmployeeId(), regionalManager.getAdminId())) {
                throw new RuntimeException("员工ID已存在: " + regionalManager.getEmployeeId());
            }
            
            // 如果密码有更新，进行加密
            if (regionalManager.getPasswordHash() != null && 
                !regionalManager.getPasswordHash().equals(existing.getPasswordHash())) {
                String encryptedPassword = encryptPassword(regionalManager.getPasswordHash());
                regionalManager.setPasswordHash(encryptedPassword);
            } else {
                // 保持原密码
                regionalManager.setPasswordHash(existing.getPasswordHash());
            }
            
            int result = regionalManagerMapper.updateRegionalManager(regionalManager);
            log.info("区域管理员更新成功, adminId: {}", regionalManager.getAdminId());
            return result;
        } catch (Exception e) {
            log.error("更新区域管理员失败, adminId: {}", regionalManager.getAdminId(), e);
            throw new RuntimeException("更新区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteRegionalManager(Long adminId) {
        try {
            log.info("删除区域管理员, adminId: {}", adminId);
            
            if (adminId == null || adminId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            
            // 验证管理员是否存在
            RegionalManager existing = regionalManagerMapper.getRegionalManagerById(adminId);
            if (existing == null) {
                throw new RuntimeException("区域管理员不存在，adminId: " + adminId);
            }
            
            int result = regionalManagerMapper.deleteRegionalManager(adminId);
            log.info("区域管理员删除成功, adminId: {}", adminId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除区域管理员失败, adminId: {}", adminId, e);
            throw new RuntimeException("删除区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateRegionalManagerStatus(Long adminId, String accountStatus) {
        try {
            log.info("更新区域管理员状态, adminId: {}, accountStatus: {}", adminId, accountStatus);
            
            if (adminId == null || adminId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            if (accountStatus == null || accountStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("账户状态不能为空");
            }
            
            // 验证管理员是否存在
            RegionalManager existing = regionalManagerMapper.getRegionalManagerById(adminId);
            if (existing == null) {
                throw new RuntimeException("区域管理员不存在，adminId: " + adminId);
            }
            
            int result = regionalManagerMapper.updateRegionalManagerStatus(adminId, accountStatus);
            log.info("区域管理员状态更新成功, adminId: {}, accountStatus: {}", adminId, accountStatus);
            return result;
        } catch (Exception e) {
            log.error("更新区域管理员状态失败, adminId: {}, accountStatus: {}", adminId, accountStatus, e);
            throw new RuntimeException("更新区域管理员状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateRegionalManagerPassword(Long adminId, String password) {
        try {
            log.info("更新区域管理员密码, adminId: {}", adminId);
            
            if (adminId == null || adminId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            
            // 验证管理员是否存在
            RegionalManager existing = regionalManagerMapper.getRegionalManagerById(adminId);
            if (existing == null) {
                throw new RuntimeException("区域管理员不存在，adminId: " + adminId);
            }
            
            // 密码加密
            String encryptedPassword = encryptPassword(password);
            
            int result = regionalManagerMapper.updateRegionalManagerPassword(adminId, encryptedPassword);
            log.info("区域管理员密码更新成功, adminId: {}", adminId);
            return result;
        } catch (Exception e) {
            log.error("更新区域管理员密码失败, adminId: {}", adminId, e);
            throw new RuntimeException("更新区域管理员密码失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateRegionalManagerZone(Long adminId, String managedZone) {
        try {
            log.info("更新区域管理员管理区域, adminId: {}, managedZone: {}", adminId, managedZone);
            
            if (adminId == null || adminId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            if (managedZone == null || managedZone.trim().isEmpty()) {
                throw new IllegalArgumentException("管理区域不能为空");
            }
            
            // 验证管理员是否存在
            RegionalManager existing = regionalManagerMapper.getRegionalManagerById(adminId);
            if (existing == null) {
                throw new RuntimeException("区域管理员不存在，adminId: " + adminId);
            }
            
            int result = regionalManagerMapper.updateRegionalManagerZone(adminId, managedZone);
            log.info("区域管理员管理区域更新成功, adminId: {}, managedZone: {}", adminId, managedZone);
            return result;
        } catch (Exception e) {
            log.error("更新区域管理员管理区域失败, adminId: {}, managedZone: {}", adminId, managedZone, e);
            throw new RuntimeException("更新区域管理员管理区域失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateLastLoginTime(Long adminId, LocalDateTime lastLoginTime) {
        try {
            log.info("更新区域管理员最后登录时间, adminId: {}, lastLoginTime: {}", adminId, lastLoginTime);
            
            if (adminId == null || adminId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            if (lastLoginTime == null) {
                throw new IllegalArgumentException("最后登录时间不能为空");
            }
            
            // 验证管理员是否存在
            RegionalManager existing = regionalManagerMapper.getRegionalManagerById(adminId);
            if (existing == null) {
                throw new RuntimeException("区域管理员不存在，adminId: " + adminId);
            }
            
            int result = regionalManagerMapper.updateLastLoginTime(adminId, lastLoginTime);
            log.info("区域管理员最后登录时间更新成功, adminId: {}", adminId);
            return result;
        } catch (Exception e) {
            log.error("更新区域管理员最后登录时间失败, adminId: {}", adminId, e);
            throw new RuntimeException("更新区域管理员最后登录时间失败: " + e.getMessage());
        }
    }

    @Override
    public int countRegionalManagersByStatus(String accountStatus) {
        try {
            log.info("统计区域管理员数量, accountStatus: {}", accountStatus);
            
            if (accountStatus == null || accountStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("账户状态不能为空");
            }
            
            return regionalManagerMapper.countRegionalManagersByStatus(accountStatus);
        } catch (Exception e) {
            log.error("统计区域管理员数量失败, accountStatus: {}", accountStatus, e);
            throw new RuntimeException("统计区域管理员数量失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isPhoneNumberExists(String phoneNumber, Long excludeAdminId) {
        try {
            log.info("检查手机号是否存在, phoneNumber: {}", phoneNumber);
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            
            return regionalManagerMapper.isPhoneNumberExists(phoneNumber, excludeAdminId);
        } catch (Exception e) {
            log.error("检查手机号是否存在失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("检查手机号是否存在失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isEmployeeIdExists(String employeeId, Long excludeAdminId) {
        try {
            log.info("检查员工ID是否存在, employeeId: {}", employeeId);
            
            if (employeeId == null || employeeId.trim().isEmpty()) {
                throw new IllegalArgumentException("员工ID不能为空");
            }
            
            return regionalManagerMapper.isEmployeeIdExists(employeeId, excludeAdminId);
        } catch (Exception e) {
            log.error("检查员工ID是否存在失败, employeeId: {}", employeeId, e);
            throw new RuntimeException("检查员工ID是否存在失败: " + e.getMessage());
        }
    }

    @Override
    public boolean validateCredentials(String phoneNumber, String password) {
        try {
            log.info("验证区域管理员凭证, phoneNumber: {}", phoneNumber);
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            
            // 密码加密
            String encryptedPassword = encryptPassword(password);
            
            return regionalManagerMapper.validateCredentials(phoneNumber, encryptedPassword);
        } catch (Exception e) {
            log.error("验证区域管理员凭证失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("验证区域管理员凭证失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean registerRegionalManager(String name, String phoneNumber, String password, String employeeId, String managedZone) {
        try {
            log.info("区域管理员注册, name: {}, phoneNumber: {}, employeeId: {}", name, phoneNumber, employeeId);
            
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("姓名不能为空");
            }
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            if (managedZone == null || managedZone.trim().isEmpty()) {
                throw new IllegalArgumentException("管理区域不能为空");
            }
            
            // 验证手机号是否已存在
            if (regionalManagerMapper.isPhoneNumberExists(phoneNumber, null)) {
                throw new RuntimeException("手机号已存在: " + phoneNumber);
            }
            
            // 验证员工ID是否已存在
            if (employeeId != null && regionalManagerMapper.isEmployeeIdExists(employeeId, null)) {
                throw new RuntimeException("员工ID已存在: " + employeeId);
            }
            
            RegionalManager regionalManager = new RegionalManager();
            regionalManager.setName(name);
            regionalManager.setPhoneNumber(phoneNumber);
            regionalManager.setPasswordHash(password); // 会在add方法中加密
            regionalManager.setEmployeeId(employeeId);
            regionalManager.setManagedZone(managedZone);
            regionalManager.setAccountStatus("active");
            
            int result = addRegionalManager(regionalManager);
            boolean success = result > 0;
            
            if (success) {
                log.info("区域管理员注册成功, adminId: {}", regionalManager.getAdminId());
            } else {
                log.error("区域管理员注册失败, phoneNumber: {}", phoneNumber);
            }
            
            return success;
        } catch (Exception e) {
            log.error("区域管理员注册失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("区域管理员注册失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean loginRegionalManager(String phoneNumber, String password) {
        log.info("区域管理员登录, phoneNumber: {}", phoneNumber);

        // 参数验证
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("手机号不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        // 验证凭证
        boolean success = validateCredentials(phoneNumber, password);

        if (success) {
            // 更新最后登录时间
            RegionalManager regionalManager = regionalManagerMapper.getRegionalManagerByPhoneNumber(phoneNumber);
            if (regionalManager != null) {
                updateLastLoginTime(regionalManager.getAdminId(), LocalDateTime.now());
            }
            log.info("区域管理员登录成功, phoneNumber: {}", phoneNumber);
        } else {
            log.warn("区域管理员登录失败, phoneNumber: {}", phoneNumber);
        }

        return success;
        // 移除try-catch，让异常向上抛给Controller统一处理
    }

    /**
     * 验证区域管理员参数
     */
    private void validateRegionalManager(RegionalManager regionalManager) {
        if (regionalManager == null) {
            throw new IllegalArgumentException("区域管理员信息不能为空");
        }
        if (regionalManager.getName() == null || regionalManager.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (regionalManager.getPhoneNumber() == null || regionalManager.getPhoneNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("手机号不能为空");
        }
        if (regionalManager.getManagedZone() == null || regionalManager.getManagedZone().trim().isEmpty()) {
            throw new IllegalArgumentException("管理区域不能为空");
        }
    }

    /**
     * 密码加密
     */
    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes());
    }

    @Override
    public RegionalManager getRegionalManagerByEmail(String email) {
        try {
            log.info("根据邮箱获取区域管理员, email: {}", email);
            if (email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("邮箱不能为空");
            }

            RegionalManager regionalManager = regionalManagerMapper.getRegionalManagerByEmail(email);
            if (regionalManager == null) {
                throw new RuntimeException("区域管理员不存在，email: " + email);
            }
            return regionalManager;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取区域管理员失败, email: {}", email, e);
            throw new RuntimeException("获取区域管理员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateRegionalManagerAvatar(Long adminId, String avatar) {
        try {
            log.info("更新区域管理员头像, adminId: {}, avatar: {}", adminId, avatar);

            if (adminId == null || adminId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            if (avatar == null || avatar.trim().isEmpty()) {
                throw new IllegalArgumentException("头像URL不能为空");
            }

            // 验证管理员是否存在
            RegionalManager existing = regionalManagerMapper.getRegionalManagerById(adminId);
            if (existing == null) {
                throw new RuntimeException("区域管理员不存在，adminId: " + adminId);
            }

            int result = regionalManagerMapper.updateRegionalManagerAvatar(adminId, avatar);
            log.info("区域管理员头像更新成功, adminId: {}", adminId);
            return result;
        } catch (Exception e) {
            log.error("更新区域管理员头像失败, adminId: {}", adminId, e);
            throw new RuntimeException("更新区域管理员头像失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateRegionalManagerEmail(Long adminId, String email) {
        try {
            log.info("更新区域管理员邮箱, adminId: {}, email: {}", adminId, email);

            if (adminId == null || adminId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            if (email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("邮箱不能为空");
            }

            // 验证管理员是否存在
            RegionalManager existing = regionalManagerMapper.getRegionalManagerById(adminId);
            if (existing == null) {
                throw new RuntimeException("区域管理员不存在，adminId: " + adminId);
            }

            // 验证邮箱是否已存在（排除当前管理员）
            if (regionalManagerMapper.isEmailExists(email, adminId)) {
                throw new RuntimeException("邮箱已存在: " + email);
            }

            int result = regionalManagerMapper.updateRegionalManagerEmail(adminId, email);
            log.info("区域管理员邮箱更新成功, adminId: {}", adminId);
            return result;
        } catch (Exception e) {
            log.error("更新区域管理员邮箱失败, adminId: {}", adminId, e);
            throw new RuntimeException("更新区域管理员邮箱失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isEmailExists(String email, Long excludeAdminId) {
        try {
            log.info("检查邮箱是否存在, email: {}", email);

            if (email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("邮箱不能为空");
            }

            return regionalManagerMapper.isEmailExists(email, excludeAdminId);
        } catch (Exception e) {
            log.error("检查邮箱是否存在失败, email: {}", email, e);
            throw new RuntimeException("检查邮箱是否存在失败: " + e.getMessage());
        }
    }






}