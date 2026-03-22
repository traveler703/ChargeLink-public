package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.RegionalManagerService;
import com.chargelink.chargelink.domain.RegionalManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import io.jsonwebtoken.Claims;
import com.chargelink.chargelink.config.JwtUtil;

@Slf4j
@Tag(name = "regional-manager", description = "区域管理员管理接口")
@RestController
@RequestMapping("/api")
public class RegionalManagerController {
    
    @Autowired
    private RegionalManagerService regionalManagerService;

    @Autowired
    private JwtUtil jwtUtil;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Operation(summary = "获取所有区域管理员", description = "从数据库中获取所有区域管理员数据")
    @GetMapping("/regional-managers")
    public CommonResult<?> getAllRegionalManagers() {
        try {
            List<RegionalManager> regionalManagers = regionalManagerService.getAllRegionalManagers();
            return CommonResult.success(regionalManagers);
        } catch (Exception e) {
            log.error("获取区域管理员列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取区域管理员列表失败");
        }
    }

    @Operation(summary = "根据ID获取区域管理员", description = "根据管理员ID获取详细信息")
    @GetMapping("/regional-managers/{adminId}")
    public CommonResult<?> getRegionalManagerById(@PathVariable Long adminId) {
        try {
            RegionalManager regionalManager = regionalManagerService.getRegionalManagerById(adminId);
            return CommonResult.success(regionalManager);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取区域管理员信息失败, adminId: {}", adminId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取区域管理员信息失败");
        }
    }

    @Operation(summary = "根据手机号获取区域管理员", description = "根据手机号获取区域管理员信息")
    @GetMapping("/regional-managers/phone/{phoneNumber}")
    public CommonResult<?> getRegionalManagerByPhoneNumber(@PathVariable String phoneNumber) {
        try {
            RegionalManager regionalManager = regionalManagerService.getRegionalManagerByPhoneNumber(phoneNumber);
            return CommonResult.success(regionalManager);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取区域管理员信息失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据员工ID获取区域管理员", description = "根据员工ID获取区域管理员信息")
    @GetMapping("/regional-managers/employee/{employeeId}")
    public CommonResult<?> getRegionalManagerByEmployeeId(@PathVariable String employeeId) {
        try {
            RegionalManager regionalManager = regionalManagerService.getRegionalManagerByEmployeeId(employeeId);
            return CommonResult.success(regionalManager);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取区域管理员信息失败, employeeId: {}", employeeId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据管理区域获取区域管理员", description = "根据管理区域获取区域管理员列表")
    @GetMapping("/regional-managers/zone/{managedZone}")
    public CommonResult<?> getRegionalManagersByZone(@PathVariable String managedZone) {
        try {
            List<RegionalManager> regionalManagers = regionalManagerService.getRegionalManagersByZone(managedZone);
            return CommonResult.success(regionalManagers);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据管理区域获取区域管理员失败, managedZone: {}", managedZone, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据账户状态获取区域管理员", description = "根据账户状态获取区域管理员列表")
    @GetMapping("/regional-managers/status/{accountStatus}")
    public CommonResult<?> getRegionalManagersByStatus(@PathVariable String accountStatus) {
        try {
            List<RegionalManager> regionalManagers = regionalManagerService.getRegionalManagersByStatus(accountStatus);
            return CommonResult.success(regionalManagers);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据账户状态获取区域管理员失败, accountStatus: {}", accountStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据注册时间范围获取区域管理员", description = "根据注册时间范围获取区域管理员列表")
    @GetMapping("/regional-managers/registration-date-range")
    public CommonResult<?> getRegionalManagersByTimeRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            LocalDateTime start = LocalDateTime.parse(startDate, DATE_TIME_FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endDate, DATE_TIME_FORMATTER);
            List<RegionalManager> regionalManagers = regionalManagerService.getRegionalManagersByTimeRange(start, end);
            return CommonResult.success(regionalManagers);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据注册时间范围获取区域管理员失败, startDate: {}, endDate: {}", startDate, endDate, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据姓名搜索区域管理员", description = "根据姓名搜索区域管理员")
    @GetMapping("/regional-managers/search")
    public CommonResult<?> searchRegionalManagersByName(@RequestParam String name) {
        try {
            List<RegionalManager> regionalManagers = regionalManagerService.searchRegionalManagersByName(name);
            return CommonResult.success(regionalManagers);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("搜索区域管理员失败, name: {}", name, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计区域管理员数量", description = "根据账户状态统计区域管理员数量")
    @GetMapping("/regional-managers/count/{accountStatus}")
    public CommonResult<?> countRegionalManagersByStatus(@PathVariable String accountStatus) {
        try {
            int count = regionalManagerService.countRegionalManagersByStatus(accountStatus);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计区域管理员数量失败, accountStatus: {}", accountStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "检查手机号是否存在", description = "检查手机号是否已存在")
    @GetMapping("/regional-managers/check-phone")
    public CommonResult<?> isPhoneNumberExists(
            @RequestParam String phoneNumber,
            @RequestParam(required = false) Long excludeAdminId) {
        try {
            boolean exists = regionalManagerService.isPhoneNumberExists(phoneNumber, excludeAdminId);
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
    @GetMapping("/regional-managers/check-employee")
    public CommonResult<?> isEmployeeIdExists(
            @RequestParam String employeeId,
            @RequestParam(required = false) Long excludeAdminId) {
        try {
            boolean exists = regionalManagerService.isEmployeeIdExists(employeeId, excludeAdminId);
            return CommonResult.success(exists);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("检查员工ID是否存在失败, employeeId: {}", employeeId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "区域管理员注册", description = "区域管理员注册接口")
    @PostMapping("/regional-managers/register")
    public CommonResult<?> registerRegionalManager(@RequestBody RegisterRequest request) {
        try {
            boolean success = regionalManagerService.registerRegionalManager(
                    request.getName(), request.getPhoneNumber(), request.getPassword(),
                    request.getEmployeeId(), request.getManagedZone()
            );
            if (success) {
                return CommonResult.success("区域管理员注册成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "区域管理员注册失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("区域管理员注册失败, phoneNumber: {}", request.getPhoneNumber(), e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "区域管理员登录", description = "区域管理员登录接口")
    @PostMapping("/regional-managers/login")
    public CommonResult<?> loginRegionalManager(@RequestBody LoginRequest request) {
        try {
            boolean success = regionalManagerService.loginRegionalManager(request.getPhoneNumber(), request.getPassword());
            if (success) {
                // 获取管理员信息
                RegionalManager manager = regionalManagerService.getRegionalManagerByPhoneNumber(request.getPhoneNumber());
                if (manager == null) {
                    return CommonResult.error(HttpStatus.UNAUTHORIZED.value(), "用户信息获取失败");
                }

                // 生成 JWT Token
                Map<String, Object> claims = new HashMap<>();
                claims.put("adminId", manager.getAdminId());
                claims.put("permission", "admin");
                String accessToken = jwtUtil.generateToken(manager.getPhoneNumber(), claims);

                // 构建返回数据
                Map<String, Object> data = new HashMap<>();
                data.put("accessToken", accessToken);
                data.put("adminId", manager.getAdminId());
                data.put("phoneNumber", manager.getPhoneNumber());
                data.put("username", manager.getName());
                data.put("permission", "admin");

                // 使用新的success方法，传入自定义消息和data
                return CommonResult.success("区域管理员登录成功", data);
            } else {
                return CommonResult.error(HttpStatus.UNAUTHORIZED.value(), "手机号或密码不正确");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.UNAUTHORIZED.value(), e.getMessage());
        } catch (Exception e) {
            log.error("区域管理员登录失败, phoneNumber: {}", request.getPhoneNumber(), e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "登录处理失败");
        }
    }




    @PostMapping("/regional-managers/userInfo")
    public CommonResult<?> getUserInfo(@RequestBody Map<String, String> request) {
        try {
            String accessToken = request.get("accessToken");
            if (accessToken == null || accessToken.isEmpty()) {
                return CommonResult.error(HttpStatus.UNAUTHORIZED.value(), "Token缺失");
            }

            Claims claims = jwtUtil.validateAndParse(accessToken);
            String phoneNumber = claims.getSubject();
            RegionalManager manager = regionalManagerService.getRegionalManagerByPhoneNumber(phoneNumber);

            if (manager == null) {
                return CommonResult.error(HttpStatus.UNAUTHORIZED.value(), "用户信息不存在");
            }

            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            Object permission = claims.get("permission");
            data.put("permissions", Arrays.asList(permission != null ? permission.toString() : "admin"));
            data.put("username", manager.getName());
            data.put("phoneNumber", manager.getPhoneNumber());
            data.put("adminId", manager.getAdminId());
            data.put("email", manager.getEmail());
            data.put("avatar", manager.getAvatar());

            return CommonResult.success("获取用户信息成功", data);
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取用户信息失败");
        }
    }

    @Operation(summary = "区域管理员登出", description = "前端删除JWT即可，后端提供登出接口以便前端流程统一")
    @PostMapping("/regional-managers/logout")
    public CommonResult<?> logout(@RequestBody(required = false) Map<String, String> request) {
        try {
            // 无状态JWT：服务端无需持久化会话，登出通常由前端丢弃token完成
            // 如需黑名单，可在此处加入存储逻辑（Redis/In-Memory）并设置过期等
            String accessToken = request != null ? request.get("accessToken") : null;
            if (accessToken != null && !accessToken.isEmpty()) {
                try {
                    jwtUtil.validateAndParse(accessToken); // 校验下格式/有效期（忽略异常）
                } catch (Exception ignore) {
                    // 忽略校验异常，登出语义上仍返回成功
                }
            }
            return CommonResult.success("登出成功");
        } catch (Exception e) {
            log.error("登出失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "登出失败");
        }
    }

    // 使用Lombok的简洁内部类定义
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        private String phoneNumber;
        private String password;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterRequest {
        private String name;
        private String phoneNumber;
        private String password;
        private String employeeId;      // 可选的，前端可以不传
        private String managedZone;
    }


    @Operation(summary = "验证区域管理员凭证", description = "验证区域管理员手机号和密码")
    @PostMapping("/regional-managers/validate-credentials")
    public CommonResult<?> validateRegionalManagerCredentials(
            @RequestParam String phoneNumber,
            @RequestParam String password) {
        try {
            boolean isValid = regionalManagerService.validateCredentials(phoneNumber, password);
            return CommonResult.success(isValid);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("验证区域管理员凭证失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "添加区域管理员", description = "向数据库中添加一个新的区域管理员")
    @PostMapping("/regional-managers")
    public CommonResult<?> addRegionalManager(@RequestBody RegionalManager regionalManager) {
        try {
            int result = regionalManagerService.addRegionalManager(regionalManager);
            if (result > 0) {
                return CommonResult.success("区域管理员添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "区域管理员添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加区域管理员失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新区域管理员信息", description = "根据管理员ID更新详细信息")
    @PutMapping("/regional-managers/{adminId}")
    public CommonResult<?> updateRegionalManager(@PathVariable Long adminId, @RequestBody RegionalManager regionalManager) {
        try {
            regionalManager.setAdminId(adminId);
            int result = regionalManagerService.updateRegionalManager(regionalManager);
            if (result > 0) {
                return CommonResult.success("区域管理员更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "区域管理员更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新区域管理员失败, adminId: {}", adminId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新区域管理员状态", description = "根据管理员ID更新账户状态")
    @PutMapping("/regional-managers/{adminId}/status")
    public CommonResult<?> updateRegionalManagerStatus(@PathVariable Long adminId, @RequestParam String accountStatus) {
        try {
            int result = regionalManagerService.updateRegionalManagerStatus(adminId, accountStatus);
            if (result > 0) {
                return CommonResult.success("区域管理员状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "区域管理员状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新区域管理员状态失败, adminId: {}, accountStatus: {}", adminId, accountStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新区域管理员密码", description = "根据管理员ID更新密码")
    @PutMapping("/regional-managers/{adminId}/password")
    public CommonResult<?> updateRegionalManagerPassword(@PathVariable Long adminId, @RequestParam String password) {
        try {
            int result = regionalManagerService.updateRegionalManagerPassword(adminId, password);
            if (result > 0) {
                return CommonResult.success("区域管理员密码更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "区域管理员密码更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新区域管理员密码失败, adminId: {}", adminId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新区域管理员管理区域", description = "根据管理员ID更新管理区域")
    @PutMapping("/regional-managers/{adminId}/zone")
    public CommonResult<?> updateRegionalManagerZone(@PathVariable Long adminId, @RequestParam String managedZone) {
        try {
            int result = regionalManagerService.updateRegionalManagerZone(adminId, managedZone);
            if (result > 0) {
                return CommonResult.success("区域管理员管理区域更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "区域管理员管理区域更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新区域管理员管理区域失败, adminId: {}, managedZone: {}", adminId, managedZone, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新最后登录时间", description = "根据管理员ID更新最后登录时间")
    @PutMapping("/regional-managers/{adminId}/last-login-time")
    public CommonResult<?> updateLastLoginTime(@PathVariable Long adminId) {
        try {
            int result = regionalManagerService.updateLastLoginTime(adminId, LocalDateTime.now());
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
            log.error("更新最后登录时间失败, adminId: {}", adminId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除区域管理员", description = "根据管理员ID删除指定区域管理员")
    @DeleteMapping("/regional-managers/{adminId}")
    public CommonResult<?> deleteRegionalManager(@PathVariable Long adminId) {
        try {
            int result = regionalManagerService.deleteRegionalManager(adminId);
            if (result > 0) {
                return CommonResult.success("区域管理员删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "区域管理员删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除区域管理员失败, adminId: {}", adminId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据邮箱获取区域管理员", description = "根据邮箱获取区域管理员信息")
    @GetMapping("/regional-managers/email/{email}")
    public CommonResult<?> getRegionalManagerByEmail(@PathVariable String email) {
        try {
            RegionalManager regionalManager = regionalManagerService.getRegionalManagerByEmail(email);
            return CommonResult.success(regionalManager);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取区域管理员信息失败, email: {}", email, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "检查邮箱是否存在", description = "检查邮箱是否已存在")
    @GetMapping("/regional-managers/check-email")
    public CommonResult<?> isEmailExists(
            @RequestParam String email,
            @RequestParam(required = false) Long excludeAdminId) {
        try {
            boolean exists = regionalManagerService.isEmailExists(email, excludeAdminId);
            return CommonResult.success(exists);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("检查邮箱是否存在失败, email: {}", email, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新区域管理员头像", description = "根据管理员ID更新头像")
    @PutMapping("/regional-managers/{adminId}/avatar")
    public CommonResult<?> updateRegionalManagerAvatar(@PathVariable Long adminId, @RequestParam String avatar) {
        try {
            int result = regionalManagerService.updateRegionalManagerAvatar(adminId, avatar);
            if (result > 0) {
                return CommonResult.success("区域管理员头像更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "区域管理员头像更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新区域管理员头像失败, adminId: {}", adminId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新区域管理员邮箱", description = "根据管理员ID更新邮箱")
    @PutMapping("/regional-managers/{adminId}/email")
    public CommonResult<?> updateRegionalManagerEmail(@PathVariable Long adminId, @RequestParam String email) {
        try {
            int result = regionalManagerService.updateRegionalManagerEmail(adminId, email);
            if (result > 0) {
                return CommonResult.success("区域管理员邮箱更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "区域管理员邮箱更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新区域管理员邮箱失败, adminId: {}", adminId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

}