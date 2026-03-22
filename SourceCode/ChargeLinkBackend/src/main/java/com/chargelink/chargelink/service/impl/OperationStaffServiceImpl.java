package com.chargelink.chargelink.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import com.chargelink.chargelink.domain.OperationStaff;
import com.chargelink.chargelink.mapper.OperationStaffMapper;
import com.chargelink.chargelink.service.OperationStaffService;

@Slf4j
@Service
public class OperationStaffServiceImpl implements OperationStaffService {
    
    @Autowired
    private OperationStaffMapper operationStaffMapper;

    @Override
    public List<OperationStaff> getAllOperationStaff() {
        try {
            log.info("获取所有运维人员");
            return operationStaffMapper.getAllOperationStaff();
        } catch (Exception e) {
            log.error("获取运维人员列表失败", e);
            throw new RuntimeException("获取运维人员列表失败: " + e.getMessage());
        }
    }

    @Override
    public OperationStaff getOperationStaffById(Long staffId) {
        try {
            log.info("根据ID获取运维人员, staffId: {}", staffId);
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("运维人员ID不能为空或小于等于0");
            }
            
            OperationStaff operationStaff = operationStaffMapper.getOperationStaffById(staffId);
            if (operationStaff == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }
            return operationStaff;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取运维人员失败, staffId: {}", staffId, e);
            throw new RuntimeException("获取运维人员失败: " + e.getMessage());
        }
    }

    @Override
    public OperationStaff getOperationStaffByPhoneNumber(String phoneNumber) {
        try {
            log.info("根据手机号获取运维人员, phoneNumber: {}", phoneNumber);
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            
            OperationStaff operationStaff = operationStaffMapper.getOperationStaffByPhoneNumber(phoneNumber);
            if (operationStaff == null) {
                throw new RuntimeException("运维人员不存在，phoneNumber: " + phoneNumber);
            }
            return operationStaff;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取运维人员失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("获取运维人员失败: " + e.getMessage());
        }
    }

    @Override
    public OperationStaff getOperationStaffByEmployeeId(String employeeId) {
        try {
            log.info("根据员工ID获取运维人员, employeeId: {}", employeeId);
            if (employeeId == null || employeeId.trim().isEmpty()) {
                throw new IllegalArgumentException("员工ID不能为空");
            }
            
            OperationStaff operationStaff = operationStaffMapper.getOperationStaffByEmployeeId(employeeId);
            if (operationStaff == null) {
                throw new RuntimeException("运维人员不存在，employeeId: " + employeeId);
            }
            return operationStaff;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取运维人员失败, employeeId: {}", employeeId, e);
            throw new RuntimeException("获取运维人员失败: " + e.getMessage());
        }
    }

    @Override
    public List<OperationStaff> getOperationStaffByZone(String assignedZone) {
        try {
            log.info("根据分配区域获取运维人员, assignedZone: {}", assignedZone);
            if (assignedZone == null || assignedZone.trim().isEmpty()) {
                throw new IllegalArgumentException("分配区域不能为空");
            }
            
            return operationStaffMapper.getOperationStaffByZone(assignedZone);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据分配区域获取运维人员失败, assignedZone: {}", assignedZone, e);
            throw new RuntimeException("获取运维人员失败: " + e.getMessage());
        }
    }

    @Override
    public List<OperationStaff> getOperationStaffByWorkStatus(String workStatus) {
        try {
            log.info("根据工作状态获取运维人员, workStatus: {}", workStatus);
            if (workStatus == null || workStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("工作状态不能为空");
            }
            
            return operationStaffMapper.getOperationStaffByWorkStatus(workStatus);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据工作状态获取运维人员失败, workStatus: {}", workStatus, e);
            throw new RuntimeException("获取运维人员失败: " + e.getMessage());
        }
    }

    @Override
    public List<OperationStaff> getOperationStaffByAccountStatus(String accountStatus) {
        try {
            log.info("根据账户状态获取运维人员, accountStatus: {}", accountStatus);
            if (accountStatus == null || accountStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("账户状态不能为空");
            }
            
            return operationStaffMapper.getOperationStaffByAccountStatus(accountStatus);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据账户状态获取运维人员失败, accountStatus: {}", accountStatus, e);
            throw new RuntimeException("获取运维人员失败: " + e.getMessage());
        }
    }

    @Override
    public List<OperationStaff> getOperationStaffByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("根据时间范围获取运维人员, startTime: {}, endTime: {}", startTime, endTime);
            if (startTime == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endTime == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startTime.isAfter(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }
            
            return operationStaffMapper.getOperationStaffByTimeRange(startTime, endTime);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据时间范围获取运维人员失败, startTime: {}, endTime: {}", startTime, endTime, e);
            throw new RuntimeException("获取运维人员失败: " + e.getMessage());
        }
    }

    @Override
    public List<OperationStaff> searchOperationStaffByName(String name) {
        try {
            log.info("根据姓名搜索运维人员, name: {}", name);
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("姓名不能为空");
            }
            
            return operationStaffMapper.searchOperationStaffByName(name);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("搜索运维人员失败, name: {}", name, e);
            throw new RuntimeException("搜索运维人员失败: " + e.getMessage());
        }
    }

    @Override
    public List<OperationStaff> getAvailableStaffInZone(String assignedZone) {
        try {
            log.info("获取区域内可用运维人员, assignedZone: {}", assignedZone);
            if (assignedZone == null || assignedZone.trim().isEmpty()) {
                throw new IllegalArgumentException("分配区域不能为空");
            }
            
            return operationStaffMapper.getAvailableStaffInZone(assignedZone);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取区域内可用运维人员失败, assignedZone: {}", assignedZone, e);
            throw new RuntimeException("获取可用运维人员失败: " + e.getMessage());
        }
    }

    @Override
    public List<OperationStaff> getStaffNearLocation(BigDecimal latitude, BigDecimal longitude, BigDecimal radius) {
        try {
            log.info("获取附近运维人员, latitude: {}, longitude: {}, radius: {}", latitude, longitude, radius);
            if (latitude == null) {
                throw new IllegalArgumentException("纬度不能为空");
            }
            if (longitude == null) {
                throw new IllegalArgumentException("经度不能为空");
            }
            if (radius == null || radius.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("半径不能为空且必须大于0");
            }
            
            return operationStaffMapper.getStaffNearLocation(latitude, longitude, radius);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取附近运维人员失败, latitude: {}, longitude: {}", latitude, longitude, e);
            throw new RuntimeException("获取附近运维人员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addOperationStaff(OperationStaff operationStaff) {
        try {
            log.info("添加运维人员, name: {}, phoneNumber: {}", 
                    operationStaff.getName(), operationStaff.getPhoneNumber());
            
            // 参数验证
            validateOperationStaff(operationStaff);
            
            // 验证手机号是否已存在
            if (operationStaffMapper.isPhoneNumberExists(operationStaff.getPhoneNumber(), null)) {
                throw new RuntimeException("手机号已存在: " + operationStaff.getPhoneNumber());
            }
            
            // 验证员工ID是否已存在
            if (operationStaff.getEmployeeId() != null && 
                operationStaffMapper.isEmployeeIdExists(operationStaff.getEmployeeId(), null)) {
                throw new RuntimeException("员工ID已存在: " + operationStaff.getEmployeeId());
            }
            
            // 设置默认值
            if (operationStaff.getAccountStatus() == null) {
                operationStaff.setAccountStatus("active");
            }
            if (operationStaff.getWorkStatus() == null) {
                operationStaff.setWorkStatus("available");
            }
            
            // 密码加密
            if (operationStaff.getPasswordHash() != null) {
                String encryptedPassword = encryptPassword(operationStaff.getPasswordHash());
                operationStaff.setPasswordHash(encryptedPassword);
            }
            
            int result = operationStaffMapper.addOperationStaff(operationStaff);
            log.info("运维人员添加成功, staffId: {}", operationStaff.getStaffId());
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("运维人员参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加运维人员失败: {}", operationStaff, e);
            throw new RuntimeException("添加运维人员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateOperationStaff(OperationStaff operationStaff) {
        try {
            log.info("更新运维人员, staffId: {}", operationStaff.getStaffId());
            
            // 参数验证
            validateOperationStaff(operationStaff);
            
            // 验证运维人员是否存在
            OperationStaff existing = operationStaffMapper.getOperationStaffById(operationStaff.getStaffId());
            if (existing == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + operationStaff.getStaffId());
            }
            
            // 验证手机号是否已存在（排除当前运维人员）
            if (operationStaffMapper.isPhoneNumberExists(operationStaff.getPhoneNumber(), operationStaff.getStaffId())) {
                throw new RuntimeException("手机号已存在: " + operationStaff.getPhoneNumber());
            }
            
            // 验证员工ID是否已存在（排除当前运维人员）
            if (operationStaff.getEmployeeId() != null && 
                operationStaffMapper.isEmployeeIdExists(operationStaff.getEmployeeId(), operationStaff.getStaffId())) {
                throw new RuntimeException("员工ID已存在: " + operationStaff.getEmployeeId());
            }
            
            // 如果密码有更新，进行加密
            if (operationStaff.getPasswordHash() != null && 
                !operationStaff.getPasswordHash().equals(existing.getPasswordHash())) {
                String encryptedPassword = encryptPassword(operationStaff.getPasswordHash());
                operationStaff.setPasswordHash(encryptedPassword);
            } else {
                // 保持原密码
                operationStaff.setPasswordHash(existing.getPasswordHash());
            }
            
            int result = operationStaffMapper.updateOperationStaff(operationStaff);
            log.info("运维人员更新成功, staffId: {}", operationStaff.getStaffId());
            return result;
        } catch (Exception e) {
            log.error("更新运维人员失败, staffId: {}", operationStaff.getStaffId(), e);
            throw new RuntimeException("更新运维人员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteOperationStaff(Long staffId) {
        try {
            log.info("删除运维人员, staffId: {}", staffId);
            
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("运维人员ID不能为空或小于等于0");
            }
            
            // 验证运维人员是否存在
            OperationStaff existing = operationStaffMapper.getOperationStaffById(staffId);
            if (existing == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }
            
            int result = operationStaffMapper.deleteOperationStaff(staffId);
            log.info("运维人员删除成功, staffId: {}", staffId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除运维人员失败, staffId: {}", staffId, e);
            throw new RuntimeException("删除运维人员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateOperationStaffStatus(Long staffId, String accountStatus) {
        try {
            log.info("更新运维人员账户状态, staffId: {}, accountStatus: {}", staffId, accountStatus);
            
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("运维人员ID不能为空或小于等于0");
            }
            if (accountStatus == null || accountStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("账户状态不能为空");
            }
            
            // 验证运维人员是否存在
            OperationStaff existing = operationStaffMapper.getOperationStaffById(staffId);
            if (existing == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }
            
            int result = operationStaffMapper.updateOperationStaffStatus(staffId, accountStatus);
            log.info("运维人员账户状态更新成功, staffId: {}, accountStatus: {}", staffId, accountStatus);
            return result;
        } catch (Exception e) {
            log.error("更新运维人员账户状态失败, staffId: {}, accountStatus: {}", staffId, accountStatus, e);
            throw new RuntimeException("更新运维人员账户状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateOperationStaffWorkStatus(Long staffId, String workStatus) {
        try {
            log.info("更新运维人员工作状态, staffId: {}, workStatus: {}", staffId, workStatus);
            
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("运维人员ID不能为空或小于等于0");
            }
            if (workStatus == null || workStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("工作状态不能为空");
            }
            
            // 验证运维人员是否存在
            OperationStaff existing = operationStaffMapper.getOperationStaffById(staffId);
            if (existing == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }
            
            int result = operationStaffMapper.updateOperationStaffWorkStatus(staffId, workStatus);
            log.info("运维人员工作状态更新成功, staffId: {}, workStatus: {}", staffId, workStatus);
            return result;
        } catch (Exception e) {
            log.error("更新运维人员工作状态失败, staffId: {}, workStatus: {}", staffId, workStatus, e);
            throw new RuntimeException("更新运维人员工作状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateOperationStaffPassword(Long staffId, String password) {
        try {
            log.info("更新运维人员密码, staffId: {}", staffId);
            
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("运维人员ID不能为空或小于等于0");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            
            // 验证运维人员是否存在
            OperationStaff existing = operationStaffMapper.getOperationStaffById(staffId);
            if (existing == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }
            
            // 密码加密
            String encryptedPassword = encryptPassword(password);
            
            int result = operationStaffMapper.updateOperationStaffPassword(staffId, encryptedPassword);
            log.info("运维人员密码更新成功, staffId: {}", staffId);
            return result;
        } catch (Exception e) {
            log.error("更新运维人员密码失败, staffId: {}", staffId, e);
            throw new RuntimeException("更新运维人员密码失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateOperationStaffZone(Long staffId, String assignedZone) {
        try {
            log.info("更新运维人员分配区域, staffId: {}, assignedZone: {}", staffId, assignedZone);
            
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("运维人员ID不能为空或小于等于0");
            }
            if (assignedZone == null || assignedZone.trim().isEmpty()) {
                throw new IllegalArgumentException("分配区域不能为空");
            }
            
            // 验证运维人员是否存在
            OperationStaff existing = operationStaffMapper.getOperationStaffById(staffId);
            if (existing == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }
            
            int result = operationStaffMapper.updateOperationStaffZone(staffId, assignedZone);
            log.info("运维人员分配区域更新成功, staffId: {}, assignedZone: {}", staffId, assignedZone);
            return result;
        } catch (Exception e) {
            log.error("更新运维人员分配区域失败, staffId: {}, assignedZone: {}", staffId, assignedZone, e);
            throw new RuntimeException("更新运维人员分配区域失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateOperationStaffLocation(Long staffId, BigDecimal latitude, BigDecimal longitude) {
        try {
            log.info("更新运维人员位置, staffId: {}, latitude: {}, longitude: {}", staffId, latitude, longitude);
            
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("运维人员ID不能为空或小于等于0");
            }
            if (latitude == null) {
                throw new IllegalArgumentException("纬度不能为空");
            }
            if (longitude == null) {
                throw new IllegalArgumentException("经度不能为空");
            }
            
            // 验证运维人员是否存在
            OperationStaff existing = operationStaffMapper.getOperationStaffById(staffId);
            if (existing == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }
            
            int result = operationStaffMapper.updateOperationStaffLocation(staffId, latitude, longitude);
            log.info("运维人员位置更新成功, staffId: {}", staffId);
            return result;
        } catch (Exception e) {
            log.error("更新运维人员位置失败, staffId: {}", staffId, e);
            throw new RuntimeException("更新运维人员位置失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateLastLoginTime(Long staffId, LocalDateTime lastLoginTime) {
        try {
            log.info("更新运维人员最后登录时间, staffId: {}, lastLoginTime: {}", staffId, lastLoginTime);
            
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("运维人员ID不能为空或小于等于0");
            }
            if (lastLoginTime == null) {
                throw new IllegalArgumentException("最后登录时间不能为空");
            }
            
            // 验证运维人员是否存在
            OperationStaff existing = operationStaffMapper.getOperationStaffById(staffId);
            if (existing == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }
            
            int result = operationStaffMapper.updateLastLoginTime(staffId, lastLoginTime);
            log.info("运维人员最后登录时间更新成功, staffId: {}", staffId);
            return result;
        } catch (Exception e) {
            log.error("更新运维人员最后登录时间失败, staffId: {}", staffId, e);
            throw new RuntimeException("更新运维人员最后登录时间失败: " + e.getMessage());
        }
    }

    @Override
    public int countOperationStaffByStatus(String accountStatus) {
        try {
            log.info("统计运维人员数量, accountStatus: {}", accountStatus);
            
            if (accountStatus == null || accountStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("账户状态不能为空");
            }
            
            return operationStaffMapper.countOperationStaffByStatus(accountStatus);
        } catch (Exception e) {
            log.error("统计运维人员数量失败, accountStatus: {}", accountStatus, e);
            throw new RuntimeException("统计运维人员数量失败: " + e.getMessage());
        }
    }

    @Override
    public int countOperationStaffByWorkStatus(String workStatus) {
        try {
            log.info("统计运维人员工作状态数量, workStatus: {}", workStatus);
            
            if (workStatus == null || workStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("工作状态不能为空");
            }
            
            return operationStaffMapper.countOperationStaffByWorkStatus(workStatus);
        } catch (Exception e) {
            log.error("统计运维人员工作状态数量失败, workStatus: {}", workStatus, e);
            throw new RuntimeException("统计运维人员工作状态数量失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isPhoneNumberExists(String phoneNumber, Long excludeStaffId) {
        try {
            log.info("检查手机号是否存在, phoneNumber: {}", phoneNumber);
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            
            return operationStaffMapper.isPhoneNumberExists(phoneNumber, excludeStaffId);
        } catch (Exception e) {
            log.error("检查手机号是否存在失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("检查手机号是否存在失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isEmployeeIdExists(String employeeId, Long excludeStaffId) {
        try {
            log.info("检查员工ID是否存在, employeeId: {}", employeeId);
            
            if (employeeId == null || employeeId.trim().isEmpty()) {
                throw new IllegalArgumentException("员工ID不能为空");
            }
            
            return operationStaffMapper.isEmployeeIdExists(employeeId, excludeStaffId);
        } catch (Exception e) {
            log.error("检查员工ID是否存在失败, employeeId: {}", employeeId, e);
            throw new RuntimeException("检查员工ID是否存在失败: " + e.getMessage());
        }
    }

    @Override
    public boolean validateCredentials(String phoneNumber, String password) {
        try {
            log.info("验证运维人员凭证, phoneNumber: {}", phoneNumber);
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            
            // 密码加密
            String encryptedPassword = encryptPassword(password);
            
            return operationStaffMapper.validateCredentials(phoneNumber, encryptedPassword);
        } catch (Exception e) {
            log.error("验证运维人员凭证失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("验证运维人员凭证失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean registerOperationStaff(String name, String phoneNumber, String password, String employeeId, String assignedZone) {
        try {
            log.info("运维人员注册, name: {}, phoneNumber: {}, employeeId: {}", name, phoneNumber, employeeId);
            
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("姓名不能为空");
            }
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            if (assignedZone == null || assignedZone.trim().isEmpty()) {
                throw new IllegalArgumentException("分配区域不能为空");
            }
            
            // 验证手机号是否已存在
            if (operationStaffMapper.isPhoneNumberExists(phoneNumber, null)) {
                throw new RuntimeException("手机号已存在: " + phoneNumber);
            }
            
            // 验证员工ID是否已存在
            if (employeeId != null && operationStaffMapper.isEmployeeIdExists(employeeId, null)) {
                throw new RuntimeException("员工ID已存在: " + employeeId);
            }
            
            OperationStaff operationStaff = new OperationStaff();
            operationStaff.setName(name);
            operationStaff.setPhoneNumber(phoneNumber);
            operationStaff.setPasswordHash(password); // 会在add方法中加密
            operationStaff.setEmployeeId(employeeId);
            operationStaff.setAssignedZone(assignedZone);
            operationStaff.setAccountStatus("active");
            operationStaff.setWorkStatus("available");
            
            int result = addOperationStaff(operationStaff);
            boolean success = result > 0;
            
            if (success) {
                log.info("运维人员注册成功, staffId: {}", operationStaff.getStaffId());
            } else {
                log.error("运维人员注册失败, phoneNumber: {}", phoneNumber);
            }
            
            return success;
        } catch (Exception e) {
            log.error("运维人员注册失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("运维人员注册失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean loginOperationStaff(String phoneNumber, String password) {
        try {
            log.info("运维人员登录, phoneNumber: {}", phoneNumber);
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            
            boolean success = validateCredentials(phoneNumber, password);
            
            if (success) {
                // 更新最后登录时间
                OperationStaff operationStaff = operationStaffMapper.getOperationStaffByPhoneNumber(phoneNumber);
                if (operationStaff != null) {
                    updateLastLoginTime(operationStaff.getStaffId(), LocalDateTime.now());
                }
                log.info("运维人员登录成功, phoneNumber: {}", phoneNumber);
            } else {
                log.warn("运维人员登录失败, phoneNumber: {}", phoneNumber);
            }
            
            return success;
        } catch (Exception e) {
            log.error("运维人员登录失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("运维人员登录失败: " + e.getMessage());
        }
    }

    @Override
    public OperationStaff findNearestAvailableStaff(BigDecimal latitude, BigDecimal longitude, String assignedZone) {
        try {
            log.info("查找最近可用运维人员, latitude: {}, longitude: {}, assignedZone: {}", latitude, longitude, assignedZone);
            
            if (latitude == null) {
                throw new IllegalArgumentException("纬度不能为空");
            }
            if (longitude == null) {
                throw new IllegalArgumentException("经度不能为空");
            }
            if (assignedZone == null || assignedZone.trim().isEmpty()) {
                throw new IllegalArgumentException("分配区域不能为空");
            }
            
            // 首先在指定区域内查找可用人员
            List<OperationStaff> availableStaff = operationStaffMapper.getAvailableStaffInZone(assignedZone);
            if (!availableStaff.isEmpty()) {
                // 如果有可用人员，返回第一个（可以根据需要实现更复杂的逻辑）
                return availableStaff.get(0);
            }
            
            // 如果在指定区域内没有可用人员，查找附近的人员
            BigDecimal radius = new BigDecimal("10"); // 10公里半径
            List<OperationStaff> nearbyStaff = operationStaffMapper.getStaffNearLocation(latitude, longitude, radius);
            if (!nearbyStaff.isEmpty()) {
                return nearbyStaff.get(0);
            }
            
            log.warn("在区域 {} 和附近未找到可用运维人员", assignedZone);
            return null;
        } catch (Exception e) {
            log.error("查找最近可用运维人员失败, latitude: {}, longitude: {}", latitude, longitude, e);
            throw new RuntimeException("查找最近可用运维人员失败: " + e.getMessage());
        }
    }

    /**
     * 验证运维人员参数
     */
    private void validateOperationStaff(OperationStaff operationStaff) {
        if (operationStaff == null) {
            throw new IllegalArgumentException("运维人员信息不能为空");
        }
        if (operationStaff.getName() == null || operationStaff.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (operationStaff.getPhoneNumber() == null || operationStaff.getPhoneNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("手机号不能为空");
        }
        if (operationStaff.getAssignedZone() == null || operationStaff.getAssignedZone().trim().isEmpty()) {
            throw new IllegalArgumentException("分配区域不能为空");
        }
    }

    /**
     * 密码加密
     */
    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes());
    }

    @Override
    @Transactional
    public Map<String, Object> batchImportOperationStaff(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, String>> errors = new ArrayList<>();
        int successCount = 0;
        int totalCount = 0;

        try {
            log.info("开始批量导入运维人员，文件名: {}", file.getOriginalFilename());

            if (file.getOriginalFilename().endsWith(".csv")) {
                return processCsvFile(file);
            }

            // 处理Excel文件
            Workbook workbook;
            if (file.getOriginalFilename().endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(file.getInputStream());
            } else {
                workbook = new HSSFWorkbook(file.getInputStream());
            }

            Sheet sheet = workbook.getSheetAt(0); // 获取第一个工作表

            // 验证表头
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("Excel文件格式错误：缺少表头");
            }

            // 检查必需的列
            String[] requiredHeaders = {"姓名", "手机号", "员工编号", "分配区域"};
            for (int i = 0; i < requiredHeaders.length; i++) {
                Cell cell = headerRow.getCell(i);
                if (cell == null || !requiredHeaders[i].equals(getCellValue(cell))) {
                    throw new IllegalArgumentException("Excel文件表头格式错误：第" + (i + 1) + "列应为'" + requiredHeaders[i] + "'");
                }
            }

            // 处理数据行
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                totalCount++;

                try {
                    OperationStaff staff = parseRowToOperationStaff(row);

                    // 验证数据
                    validateOperationStaff(staff);

                    // 检查是否已存在
                    if (isPhoneNumberExists(staff.getPhoneNumber(), null)) {
                        errors.add(Map.of(
                            "row", String.valueOf(i + 1),
                            "error", "手机号已存在: " + staff.getPhoneNumber()
                        ));
                        continue;
                    }

                    if (isEmployeeIdExists(staff.getEmployeeId(), null)) {
                        errors.add(Map.of(
                            "row", String.valueOf(i + 1),
                            "error", "员工编号已存在: " + staff.getEmployeeId()
                        ));
                        continue;
                    }

                    // 设置默认值
                    staff.setPasswordHash(encryptPassword("123456")); // 默认密码
                    staff.setWorkStatus("available"); // 默认工作状态
                    staff.setAccountStatus("active"); // 默认账户状态
                    staff.setCreatedTime(LocalDateTime.now());

                    // 添加到数据库
                    int addResult = operationStaffMapper.addOperationStaff(staff);
                    if (addResult > 0) {
                        successCount++;
                        log.info("成功导入运维人员: {} - {}", staff.getEmployeeId(), staff.getName());
                    }

                } catch (Exception e) {
                    errors.add(Map.of(
                        "row", String.valueOf(i + 1),
                        "error", "导入失败: " + e.getMessage()
                    ));
                    log.warn("第{}行导入失败: {}", i + 1, e.getMessage());
                }
            }

            workbook.close();

            result.put("totalCount", totalCount);
            result.put("successCount", successCount);
            result.put("failureCount", totalCount - successCount);
            result.put("errors", errors);

            log.info("批量导入完成，总数: {}, 成功: {}, 失败: {}", totalCount, successCount, totalCount - successCount);

        } catch (Exception e) {
            log.error("批量导入运维人员失败", e);
            throw new RuntimeException("批量导入失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 解析Excel行数据为OperationStaff对象
     */
    private OperationStaff parseRowToOperationStaff(Row row) {
        OperationStaff staff = new OperationStaff();

        staff.setName(getCellValue(row.getCell(0))); // 姓名
        staff.setPhoneNumber(getCellValue(row.getCell(1))); // 手机号
        staff.setEmployeeId(getCellValue(row.getCell(2))); // 员工编号
        staff.setAssignedZone(getCellValue(row.getCell(3))); // 分配区域

        // 可选字段
        String workStatus = getCellValue(row.getCell(4));
        if (workStatus != null && !workStatus.isEmpty()) {
            staff.setWorkStatus(workStatus);
        }

        String accountStatus = getCellValue(row.getCell(5));
        if (accountStatus != null && !accountStatus.isEmpty()) {
            staff.setAccountStatus(accountStatus);
        }

        return staff;
    }

    /**
     * 获取单元格的字符串值
     */
    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    /**
     * 处理CSV文件
     */
    private Map<String, Object> processCsvFile(MultipartFile file) throws Exception {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, String>> errors = new ArrayList<>();
        int successCount = 0;
        int totalCount = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), "UTF-8"))) {

            // 跳过BOM行（如果存在）
            String firstLine = reader.readLine();
            if (firstLine != null && firstLine.startsWith("\uFEFF")) {
                firstLine = firstLine.substring(1);
            }

            if (firstLine == null) {
                throw new IllegalArgumentException("CSV文件格式错误：文件为空");
            }

            // 解析表头
            String[] headers = firstLine.split(",");
            String[] requiredHeaders = {"姓名", "手机号", "员工编号", "分配区域"};

            // 验证表头
            if (headers.length < 4) {
                throw new IllegalArgumentException("CSV文件表头格式错误：列数不足");
            }

            for (int i = 0; i < requiredHeaders.length; i++) {
                if (i >= headers.length || !requiredHeaders[i].equals(headers[i].trim().replace("\"", ""))) {
                    throw new IllegalArgumentException("CSV文件表头格式错误：第" + (i + 1) + "列应为'" + requiredHeaders[i] + "'");
                }
            }

            // 处理数据行
            String line;
            int rowNum = 2; // CSV行号从2开始（第1行是表头）
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                totalCount++;
                try {
                    // 解析CSV行
                    String[] fields = parseCsvLine(line);
                    if (fields.length < 4) {
                        errors.add(Map.of(
                            "row", String.valueOf(rowNum),
                            "error", "数据列数不足"
                        ));
                        continue;
                    }

                    // 创建OperationStaff对象
                    OperationStaff staff = new OperationStaff();
                    staff.setName(cleanField(fields[0]));
                    staff.setPhoneNumber(cleanField(fields[1]));
                    staff.setEmployeeId(cleanField(fields[2]));
                    staff.setAssignedZone(cleanField(fields[3]));

                    // 可选字段
                    if (fields.length > 5) {
                        String workStatus = cleanField(fields[4]);
                        if (!workStatus.isEmpty()) {
                            staff.setWorkStatus(workStatus);
                        }

                        String accountStatus = cleanField(fields[5]);
                        if (!accountStatus.isEmpty()) {
                            staff.setAccountStatus(accountStatus);
                        }
                    } else if (fields.length > 4) {
                        String workStatus = cleanField(fields[4]);
                        if (!workStatus.isEmpty()) {
                            staff.setWorkStatus(workStatus);
                        }
                    }

                    // 验证数据
                    validateOperationStaff(staff);

                    // 检查是否已存在
                    if (isPhoneNumberExists(staff.getPhoneNumber(), null)) {
                        errors.add(Map.of(
                            "row", String.valueOf(rowNum),
                            "error", "手机号已存在: " + staff.getPhoneNumber()
                        ));
                        continue;
                    }

                    if (isEmployeeIdExists(staff.getEmployeeId(), null)) {
                        errors.add(Map.of(
                            "row", String.valueOf(rowNum),
                            "error", "员工编号已存在: " + staff.getEmployeeId()
                        ));
                        continue;
                    }

                    // 设置默认值
                    staff.setPasswordHash(encryptPassword("123456")); // 默认密码
                    if (staff.getWorkStatus() == null) {
                        staff.setWorkStatus("available");
                    }
                    if (staff.getAccountStatus() == null) {
                        staff.setAccountStatus("active");
                    }
                    staff.setCreatedTime(LocalDateTime.now());

                    // 添加到数据库
                    int addResult = operationStaffMapper.addOperationStaff(staff);
                    if (addResult > 0) {
                        successCount++;
                        log.info("成功导入运维人员: {} - {}", staff.getEmployeeId(), staff.getName());
                    }

                } catch (Exception e) {
                    errors.add(Map.of(
                        "row", String.valueOf(rowNum),
                        "error", "导入失败: " + e.getMessage()
                    ));
                    log.warn("第{}行导入失败: {}", rowNum, e.getMessage());
                }
                rowNum++;
            }
        }

        result.put("totalCount", totalCount);
        result.put("successCount", successCount);
        result.put("failureCount", totalCount - successCount);
        result.put("errors", errors);

        log.info("CSV批量导入完成，总数: {}, 成功: {}, 失败: {}", totalCount, successCount, totalCount - successCount);

        return result;
    }

    /**
     * 解析CSV行数据，处理引号和逗号
     */
    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                // 处理引号
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // 双引号转义
                    currentField.append('"');
                    i++; // 跳过下一个引号
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                // 字段分隔符
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }

        // 添加最后一个字段
        fields.add(currentField.toString());

        return fields.toArray(new String[0]);
    }

    /**
     * 清理字段值，去除引号和空白
     */
    private String cleanField(String field) {
        if (field == null) return "";
        return field.trim().replaceAll("^\"|\"$", "");
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportOperationStaffToExcel(String workStatus, String accountStatus) {
        try {
            log.info("开始导出运维人员数据, workStatus: {}, accountStatus: {}", workStatus, accountStatus);

            // 获取要导出的数据
            List<OperationStaff> staffList = getAllOperationStaff();

            // 应用过滤条件
            if (workStatus != null && !workStatus.trim().isEmpty()) {
                staffList = staffList.stream()
                        .filter(staff -> workStatus.equals(staff.getWorkStatus()))
                        .collect(java.util.stream.Collectors.toList());
            }

            if (accountStatus != null && !accountStatus.trim().isEmpty()) {
                staffList = staffList.stream()
                        .filter(staff -> accountStatus.equals(staff.getAccountStatus()))
                        .collect(java.util.stream.Collectors.toList());
            }

            log.info("导出数据条数: {}", staffList.size());

            // 创建工作簿
            org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("运维人员数据");

            // 创建表头
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            String[] headers = {"人员ID", "姓名", "联系电话", "员工编号", "分配区域", "工作状态", "账户状态", "创建时间", "最后登录时间"};

            org.apache.poi.ss.usermodel.CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 填充数据
            org.apache.poi.ss.usermodel.CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setWrapText(true);

            int rowNum = 1;
            for (OperationStaff staff : staffList) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(staff.getStaffId() != null ? staff.getStaffId() : 0);
                row.createCell(1).setCellValue(staff.getName() != null ? staff.getName() : "");
                row.createCell(2).setCellValue(staff.getPhoneNumber() != null ? staff.getPhoneNumber() : "");
                row.createCell(3).setCellValue(staff.getEmployeeId() != null ? staff.getEmployeeId() : "");
                row.createCell(4).setCellValue(staff.getAssignedZone() != null ? staff.getAssignedZone() : "");
                row.createCell(5).setCellValue(getWorkStatusText(staff.getWorkStatus()));
                row.createCell(6).setCellValue(getAccountStatusText(staff.getAccountStatus()));

                // 处理时间格式
                org.apache.poi.ss.usermodel.Cell createTimeCell = row.createCell(7);
                if (staff.getCreatedTime() != null) {
                    createTimeCell.setCellValue(staff.getCreatedTime().toString());
                } else {
                    createTimeCell.setCellValue("");
                }

                org.apache.poi.ss.usermodel.Cell loginTimeCell = row.createCell(8);
                if (staff.getLastLoginTime() != null) {
                    loginTimeCell.setCellValue(staff.getLastLoginTime().toString());
                } else {
                    loginTimeCell.setCellValue("");
                }
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                // 设置最小列宽
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i), 3000));
            }

            // 写入字节数组
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();

            byte[] result = outputStream.toByteArray();
            log.info("运维人员数据导出完成，文件大小: {} bytes", result.length);

            return result;
        } catch (Exception e) {
            log.error("导出运维人员数据失败", e);
            throw new RuntimeException("导出运维人员数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取工作状态中文描述
     */
    private String getWorkStatusText(String workStatus) {
        if (workStatus == null) return "未知";
        switch (workStatus) {
            case "available": return "可用";
            case "busy": return "忙碌";
            case "off_duty": return "下班";
            case "on_duty": return "值班";
            default: return workStatus;
        }
    }

    /**
     * 获取账户状态中文描述
     */
    private String getAccountStatusText(String accountStatus) {
        if (accountStatus == null) return "未知";
        switch (accountStatus) {
            case "active": return "活跃";
            case "inactive": return "非活跃";
            case "banned": return "已禁用";
            case "suspended": return "已暂停";
            default: return accountStatus;
        }
    }
}