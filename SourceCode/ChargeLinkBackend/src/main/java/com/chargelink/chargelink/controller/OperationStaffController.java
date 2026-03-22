package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.OperationStaffService;
import com.chargelink.chargelink.domain.OperationStaff;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Tag(name = "operation-staff", description = "运维人员管理接口")
@RestController
@RequestMapping("/api")
public class OperationStaffController {
    
    @Autowired
    private OperationStaffService operationStaffService;

    @Operation(summary = "获取所有运维人员", description = "从数据库中获取所有运维人员数据")
    @GetMapping("/operation-staff")
    public CommonResult<?> getAllOperationStaff() {
        try {
            List<OperationStaff> operationStaffList = operationStaffService.getAllOperationStaff();
            return CommonResult.success(operationStaffList);
        } catch (Exception e) {
            log.error("获取运维人员列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取运维人员列表失败");
        }
    }

    @Operation(summary = "根据ID获取运维人员", description = "根据运维人员ID获取详细信息")
    @GetMapping("/operation-staff/{staffId}")
    public CommonResult<?> getOperationStaffById(@PathVariable Long staffId) {
        try {
            OperationStaff operationStaff = operationStaffService.getOperationStaffById(staffId);
            return CommonResult.success(operationStaff);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取运维人员信息失败, staffId: {}", staffId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取运维人员信息失败");
        }
    }

    @Operation(summary = "根据手机号获取运维人员", description = "根据手机号获取运维人员信息")
    @GetMapping("/operation-staff/phone/{phoneNumber}")
    public CommonResult<?> getOperationStaffByPhoneNumber(@PathVariable String phoneNumber) {
        try {
            OperationStaff operationStaff = operationStaffService.getOperationStaffByPhoneNumber(phoneNumber);
            return CommonResult.success(operationStaff);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取运维人员信息失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据员工ID获取运维人员", description = "根据员工ID获取运维人员信息")
    @GetMapping("/operation-staff/employee/{employeeId}")
    public CommonResult<?> getOperationStaffByEmployeeId(@PathVariable String employeeId) {
        try {
            OperationStaff operationStaff = operationStaffService.getOperationStaffByEmployeeId(employeeId);
            return CommonResult.success(operationStaff);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取运维人员信息失败, employeeId: {}", employeeId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据分配区域获取运维人员", description = "根据分配区域获取运维人员列表")
    @GetMapping("/operation-staff/zone/{assignedZone}")
    public CommonResult<?> getOperationStaffByZone(@PathVariable String assignedZone) {
        try {
            List<OperationStaff> operationStaffList = operationStaffService.getOperationStaffByZone(assignedZone);
            return CommonResult.success(operationStaffList);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据分配区域获取运维人员失败, assignedZone: {}", assignedZone, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据工作状态获取运维人员", description = "根据工作状态获取运维人员列表")
    @GetMapping("/operation-staff/work-status/{workStatus}")
    public CommonResult<?> getOperationStaffByWorkStatus(@PathVariable String workStatus) {
        try {
            List<OperationStaff> operationStaffList = operationStaffService.getOperationStaffByWorkStatus(workStatus);
            return CommonResult.success(operationStaffList);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据工作状态获取运维人员失败, workStatus: {}", workStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据账户状态获取运维人员", description = "根据账户状态获取运维人员列表")
    @GetMapping("/operation-staff/account-status/{accountStatus}")
    public CommonResult<?> getOperationStaffByAccountStatus(@PathVariable String accountStatus) {
        try {
            List<OperationStaff> operationStaffList = operationStaffService.getOperationStaffByAccountStatus(accountStatus);
            return CommonResult.success(operationStaffList);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据账户状态获取运维人员失败, accountStatus: {}", accountStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取区域内可用运维人员", description = "获取指定区域内可用的运维人员")
    @GetMapping("/operation-staff/available/{assignedZone}")
    public CommonResult<?> getAvailableStaffInZone(@PathVariable String assignedZone) {
        try {
            List<OperationStaff> operationStaffList = operationStaffService.getAvailableStaffInZone(assignedZone);
            return CommonResult.success(operationStaffList);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取区域内可用运维人员失败, assignedZone: {}", assignedZone, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取附近运维人员", description = "根据经纬度获取附近的运维人员")
    @GetMapping("/operation-staff/nearby")
    public CommonResult<?> getStaffNearLocation(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "10") BigDecimal radius) {
        try {
            List<OperationStaff> operationStaffList = operationStaffService.getStaffNearLocation(latitude, longitude, radius);
            return CommonResult.success(operationStaffList);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取附近运维人员失败, latitude: {}, longitude: {}", latitude, longitude, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "查找最近可用运维人员", description = "根据位置和区域查找最近的可用运维人员")
    @GetMapping("/operation-staff/nearest-available")
    public CommonResult<?> findNearestAvailableStaff(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam String assignedZone) {
        try {
            OperationStaff operationStaff = operationStaffService.findNearestAvailableStaff(latitude, longitude, assignedZone);
            return CommonResult.success(operationStaff);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("查找最近可用运维人员失败, latitude: {}, longitude: {}", latitude, longitude, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据姓名搜索运维人员", description = "根据姓名搜索运维人员")
    @GetMapping("/operation-staff/search")
    public CommonResult<?> searchOperationStaffByName(@RequestParam String name) {
        try {
            List<OperationStaff> operationStaffList = operationStaffService.searchOperationStaffByName(name);
            return CommonResult.success(operationStaffList);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("搜索运维人员失败, name: {}", name, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计运维人员数量", description = "根据账户状态统计运维人员数量")
    @GetMapping("/operation-staff/count/{accountStatus}")
    public CommonResult<?> countOperationStaffByStatus(@PathVariable String accountStatus) {
        try {
            int count = operationStaffService.countOperationStaffByStatus(accountStatus);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计运维人员数量失败, accountStatus: {}", accountStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计运维人员工作状态数量", description = "根据工作状态统计运维人员数量")
    @GetMapping("/operation-staff/count-work-status/{workStatus}")
    public CommonResult<?> countOperationStaffByWorkStatus(@PathVariable String workStatus) {
        try {
            int count = operationStaffService.countOperationStaffByWorkStatus(workStatus);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计运维人员工作状态数量失败, workStatus: {}", workStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "检查手机号是否存在", description = "检查手机号是否已存在")
    @GetMapping("/operation-staff/check-phone")
    public CommonResult<?> isPhoneNumberExists(
            @RequestParam String phoneNumber,
            @RequestParam(required = false) Long excludeStaffId) {
        try {
            boolean exists = operationStaffService.isPhoneNumberExists(phoneNumber, excludeStaffId);
            return CommonResult.success(exists);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("检查手机号是否存在失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "检查员工ID是否存在", description = "检查员工ID是否已存在")
    @GetMapping("/operation-staff/check-employee")
    public CommonResult<?> isEmployeeIdExists(
            @RequestParam String employeeId,
            @RequestParam(required = false) Long excludeStaffId) {
        try {
            boolean exists = operationStaffService.isEmployeeIdExists(employeeId, excludeStaffId);
            return CommonResult.success(exists);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("检查员工ID是否存在失败, employeeId: {}", employeeId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "运维人员注册", description = "运维人员注册接口")
    @PostMapping("/operation-staff/register")
    public CommonResult<?> registerOperationStaff(
            @RequestParam String name,
            @RequestParam String phoneNumber,
            @RequestParam String password,
            @RequestParam(required = false) String employeeId,
            @RequestParam String assignedZone) {
        try {
            boolean success = operationStaffService.registerOperationStaff(name, phoneNumber, password, employeeId, assignedZone);
            if (success) {
                return CommonResult.success("运维人员注册成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "运维人员注册失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("运维人员注册失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "运维人员登录", description = "运维人员登录接口")
    @PostMapping("/operation-staff/login")
    public CommonResult<?> loginOperationStaff(
            @RequestParam String phoneNumber,
            @RequestParam String password) {
        try {
            boolean success = operationStaffService.loginOperationStaff(phoneNumber, password);
            if (success) {
                return CommonResult.success("运维人员登录成功");
            } else {
                return CommonResult.error(HttpStatus.UNAUTHORIZED.value(), "运维人员登录失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.UNAUTHORIZED.value(), e.getMessage());
        } catch (Exception e) {
            log.error("运维人员登录失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "验证运维人员凭证", description = "验证运维人员手机号和密码")
    @PostMapping("/operation-staff/validate-credentials")
    public CommonResult<?> validateOperationStaffCredentials(
            @RequestParam String phoneNumber,
            @RequestParam String password) {
        try {
            boolean isValid = operationStaffService.validateCredentials(phoneNumber, password);
            return CommonResult.success(isValid);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("验证运维人员凭证失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "添加运维人员", description = "向数据库中添加一个新的运维人员")
    @PostMapping("/operation-staff")
    public CommonResult<?> addOperationStaff(@RequestBody OperationStaff operationStaff) {
        try {
            int result = operationStaffService.addOperationStaff(operationStaff);
            if (result > 0) {
                return CommonResult.success("运维人员添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "运维人员添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加运维人员失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新运维人员信息", description = "根据运维人员ID更新详细信息")
    @PutMapping("/operation-staff/{staffId}")
    public CommonResult<?> updateOperationStaff(@PathVariable Long staffId, @RequestBody OperationStaff operationStaff) {
        try {
            operationStaff.setStaffId(staffId);
            int result = operationStaffService.updateOperationStaff(operationStaff);
            if (result > 0) {
                return CommonResult.success("运维人员更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "运维人员更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新运维人员失败, staffId: {}", staffId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新运维人员账户状态", description = "根据运维人员ID更新账户状态")
    @PutMapping("/operation-staff/{staffId}/status")
    public CommonResult<?> updateOperationStaffStatus(@PathVariable Long staffId, @RequestParam String accountStatus) {
        try {
            int result = operationStaffService.updateOperationStaffStatus(staffId, accountStatus);
            if (result > 0) {
                return CommonResult.success("运维人员账户状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "运维人员账户状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新运维人员账户状态失败, staffId: {}, accountStatus: {}", staffId, accountStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新运维人员工作状态", description = "根据运维人员ID更新工作状态")
    @PutMapping("/operation-staff/{staffId}/work-status")
    public CommonResult<?> updateOperationStaffWorkStatus(@PathVariable Long staffId, @RequestParam String workStatus) {
        try {
            int result = operationStaffService.updateOperationStaffWorkStatus(staffId, workStatus);
            if (result > 0) {
                return CommonResult.success("运维人员工作状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "运维人员工作状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新运维人员工作状态失败, staffId: {}, workStatus: {}", staffId, workStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新运维人员密码", description = "根据运维人员ID更新密码")
    @PutMapping("/operation-staff/{staffId}/password")
    public CommonResult<?> updateOperationStaffPassword(@PathVariable Long staffId, @RequestParam String password) {
        try {
            int result = operationStaffService.updateOperationStaffPassword(staffId, password);
            if (result > 0) {
                return CommonResult.success("运维人员密码更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "运维人员密码更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新运维人员密码失败, staffId: {}", staffId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新运维人员分配区域", description = "根据运维人员ID更新分配区域")
    @PutMapping("/operation-staff/{staffId}/zone")
    public CommonResult<?> updateOperationStaffZone(@PathVariable Long staffId, @RequestParam String assignedZone) {
        try {
            int result = operationStaffService.updateOperationStaffZone(staffId, assignedZone);
            if (result > 0) {
                return CommonResult.success("运维人员分配区域更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "运维人员分配区域更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新运维人员分配区域失败, staffId: {}, assignedZone: {}", staffId, assignedZone, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新运维人员位置", description = "根据运维人员ID更新位置")
    @PutMapping("/operation-staff/{staffId}/location")
    public CommonResult<?> updateOperationStaffLocation(
            @PathVariable Long staffId,
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude) {
        try {
            int result = operationStaffService.updateOperationStaffLocation(staffId, latitude, longitude);
            if (result > 0) {
                return CommonResult.success("运维人员位置更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "运维人员位置更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新运维人员位置失败, staffId: {}, latitude: {}, longitude: {}", staffId, latitude, longitude, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新最后登录时间", description = "根据运维人员ID更新最后登录时间")
    @PutMapping("/operation-staff/{staffId}/last-login-time")
    public CommonResult<?> updateLastLoginTime(@PathVariable Long staffId) {
        try {
            int result = operationStaffService.updateLastLoginTime(staffId, LocalDateTime.now());
            if (result > 0) {
                return CommonResult.success("最后登录时间更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "最后登录时间更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新最后登录时间失败, staffId: {}", staffId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "Excel批量导入运维人员", description = "通过Excel文件批量导入运维人员")
    @PostMapping("/operation-staff/batch-import")
    public CommonResult<?> batchImportOperationStaff(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "上传文件不能为空");
            }

            // 验证文件类型
            String filename = file.getOriginalFilename();
            if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls") && !filename.endsWith(".csv"))) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "请上传Excel文件(.xlsx或.xls格式)或CSV文件(.csv格式)");
            }

            Map<String, Object> result = operationStaffService.batchImportOperationStaff(file);

            if ((int) result.get("successCount") > 0) {
                return CommonResult.success(result);
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "批量导入失败，没有成功导入任何数据");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("批量导入运维人员失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "Excel导出运维人员", description = "导出运维人员数据为Excel文件")
    @GetMapping("/operation-staff/export")
    public ResponseEntity<byte[]> exportOperationStaff(
            @RequestParam(value = "workStatus", required = false) String workStatus,
            @RequestParam(value = "accountStatus", required = false) String accountStatus) {
        try {
            log.info("导出运维人员数据, workStatus: {}, accountStatus: {}", workStatus, accountStatus);
            byte[] excelData = operationStaffService.exportOperationStaffToExcel(workStatus, accountStatus);

            String fileName = "运维人员数据_" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";

            // 对文件名进行URL编码以支持中文
            String encodedFileName = java.net.URLEncoder.encode(fileName, java.nio.charset.StandardCharsets.UTF_8);

            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName)
                    .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(excelData);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("导出运维人员数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "删除运维人员", description = "根据运维人员ID删除指定运维人员")
    @DeleteMapping("/operation-staff/{staffId}")
    public CommonResult<?> deleteOperationStaff(@PathVariable Long staffId) {
        try {
            int result = operationStaffService.deleteOperationStaff(staffId);
            if (result > 0) {
                return CommonResult.success("运维人员删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "运维人员删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除运维人员失败, staffId: {}", staffId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}