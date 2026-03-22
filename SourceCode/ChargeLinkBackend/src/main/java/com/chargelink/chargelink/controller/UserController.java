package com.chargelink.chargelink.controller;

import com.chargelink.chargelink.DTO.UserDTO;
import com.chargelink.chargelink.DTO.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.UserService;
import com.chargelink.chargelink.domain.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Tag(name = "user", description = "用户管理接口")
@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Operation(summary = "获取所有用户", description = "从数据库中获取所有用户数据（支持分页）")
    @GetMapping("/users")
    public CommonResult<PageResult<UserDTO>> getAllUsers(
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            PageResult<UserDTO> pageResult = userService.getUsersByPage(currentPage, pageSize);
            return CommonResult.success(pageResult);
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取用户列表失败");
        }
    }



    @Operation(summary = "根据ID获取用户", description = "根据用户ID获取详细信息")
    @GetMapping("/users/{userId}")
    public CommonResult<UserDTO> getUserById(@PathVariable Long userId) {
        try {
            return CommonResult.success(userService.getUserDTOById(userId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户信息失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取用户信息失败");
        }
    }

    @Operation(summary = "根据手机号获取用户", description = "根据手机号获取用户信息")
    @GetMapping("/users/phone/{phoneNumber}")
    public CommonResult<UserDTO> getUserByPhoneNumber(@PathVariable String phoneNumber) {
        try {
            return CommonResult.success(userService.getUserDTOByPhoneNumber(phoneNumber));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户信息失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据会员等级获取用户", description = "根据会员等级获取用户列表（支持分页）")
    @GetMapping("/users/membership-level/{membershipLevel}")
    public CommonResult<PageResult<UserDTO>> getUsersByMembershipLevel(
            @PathVariable String membershipLevel,
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            PageResult<UserDTO> pageResult = userService.getUsersByMembershipLevelByPage(currentPage, pageSize, membershipLevel);
            return CommonResult.success(pageResult);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据会员等级获取用户失败, membershipLevel: {}", membershipLevel, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据账户状态获取用户", description = "根据账户状态获取用户列表")
    @GetMapping("/users/account-status/{accountStatus}")
    public CommonResult<?> getUsersByAccountStatus(@PathVariable String accountStatus) {
        try {
            return CommonResult.success(userService.getUsersByAccountStatus(accountStatus));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据账户状态获取用户失败, accountStatus: {}", accountStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据注册时间范围获取用户", description = "根据注册时间范围获取用户列表")
    @GetMapping("/users/registration-date-range")
    public CommonResult<?> getUsersByRegistrationDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            LocalDateTime start = LocalDateTime.parse(startDate, DATE_TIME_FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endDate, DATE_TIME_FORMATTER);
            return CommonResult.success(userService.getUsersByRegistrationDateRange(start, end));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据注册时间范围获取用户失败, startDate: {}, endDate: {}", startDate, endDate, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计用户数量", description = "根据账户状态统计用户数量")
    @GetMapping("/users/count/{accountStatus}")
    public CommonResult<?> countUsersByStatus(@PathVariable String accountStatus) {
        try {
            int count = userService.countUsersByStatus(accountStatus);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计用户数量失败, accountStatus: {}", accountStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "用户注册", description = "用户注册接口")
    @PostMapping("/users/register")
    public CommonResult<?> registerUser(
            @RequestParam String phoneNumber,
            @RequestParam String password,
            @RequestParam(required = false) String nickname) {
        try {
            boolean success = userService.registerUser(phoneNumber, password, nickname);
            if (success) {
                return CommonResult.success("用户注册成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "用户注册失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("用户注册失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "用户登录", description = "用户登录接口")
    @PostMapping("/users/login")
    public CommonResult<?> loginUser(
            @RequestParam String phoneNumber,
            @RequestParam String password) {
        try {
            boolean success = userService.loginUser(phoneNumber, password);
            if (success) {
                return CommonResult.success("用户登录成功");
            } else {
                return CommonResult.error(HttpStatus.UNAUTHORIZED.value(), "用户登录失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.UNAUTHORIZED.value(), e.getMessage());
        } catch (Exception e) {
            log.error("用户登录失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "验证用户凭证", description = "验证用户手机号和密码")
    @PostMapping("/users/validate-credentials")
    public CommonResult<?> validateUserCredentials(
            @RequestParam String phoneNumber,
            @RequestParam String password) {
        try {
            boolean isValid = userService.validateUserCredentials(phoneNumber, password);
            return CommonResult.success(isValid);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("验证用户凭证失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "忘记密码", description = "通过手机号重置密码")
    @PostMapping("/users/forgot-password")
    public CommonResult<?> forgotPassword(
            @RequestParam String phoneNumber,
            @RequestParam String password) {
        try {
            boolean success = userService.forgotPassword(phoneNumber, password);
            if (success) {
                return CommonResult.success("密码重置成功");
            } else {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "用户手机号不存在");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("忘记密码失败, phoneNumber: {}", phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }



    @Operation(summary = "更新用户状态", description = "根据用户ID更新账户状态")
    @PutMapping("/users/{userId}/status")
    public CommonResult<?> updateUserStatus(@PathVariable Long userId, @RequestParam String accountStatus) {
        try {
            int result = userService.updateUserStatus(userId, accountStatus);
            if (result > 0) {
                return CommonResult.success("用户状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "用户状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新用户状态失败, userId: {}, accountStatus: {}", userId, accountStatus, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }







    @Operation(summary = "更新会员等级", description = "根据用户ID更新会员等级")
    @PutMapping("/users/{userId}/membership-level")
    public CommonResult<?> updateMembershipLevel(@PathVariable Long userId, @RequestParam String membershipLevel) {
        try {
            int result = userService.updateMembershipLevel(userId, membershipLevel);
            if (result > 0) {
                return CommonResult.success("会员等级更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "会员等级更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新会员等级失败, userId: {}, membershipLevel: {}", userId, membershipLevel, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新密码", description = "根据用户ID更新密码")
    @PutMapping("/users/{userId}/password")
    public CommonResult<?> updatePassword(@PathVariable Long userId, @RequestParam String password) {
        try {
            int result = userService.updatePassword(userId, password);
            if (result > 0) {
                return CommonResult.success("密码更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "密码更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新密码失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }





    @Operation(summary = "更新最后登录时间", description = "根据用户ID更新最后登录时间")
    @PutMapping("/users/{userId}/last-login-time")
    public CommonResult<?> updateLastLoginTime(@PathVariable Long userId) {
        try {
            int result = userService.updateLastLoginTime(userId, LocalDateTime.now());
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
            log.error("更新最后登录时间失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新用户昵称", description = "根据用户ID更新用户昵称")
    @PutMapping("/users/{userId}/nickname")
    public CommonResult<?> updateNickname(@PathVariable Long userId, @RequestParam String nickname) {
        try {
            int result = userService.updateNickname(userId, nickname);
            if (result > 0) {
                return CommonResult.success("用户昵称更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "用户昵称更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新用户昵称失败, userId: {}, nickname: {}", userId, nickname, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新联系电话", description = "根据用户ID更新联系电话")
    @PutMapping("/users/{userId}/phone-number")
    public CommonResult<?> updatePhoneNumber(@PathVariable Long userId, @RequestParam String phoneNumber) {
        try {
            int result = userService.updatePhoneNumber(userId, phoneNumber);
            if (result > 0) {
                return CommonResult.success("联系电话更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "联系电话更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新联系电话失败, userId: {}, phoneNumber: {}", userId, phoneNumber, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新邮箱", description = "根据用户ID更新邮箱")
    @PutMapping("/users/{userId}/email")
    public CommonResult<?> updateEmail(@PathVariable Long userId, @RequestParam String email) {
        try {
            int result = userService.updateEmail(userId, email);
            if (result > 0) {
                return CommonResult.success("邮箱更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "邮箱更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新邮箱失败, userId: {}, email: {}", userId, email, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新头像", description = "根据用户ID更新头像URL")
    @PutMapping("/users/{userId}/avatar")
    public CommonResult<?> updateAvatar(@PathVariable Long userId, @RequestParam String avatarUrl) {
        try {
            int result = userService.updateAvatar(userId, avatarUrl);
            if (result > 0) {
                return CommonResult.success("头像更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "头像更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新头像失败, userId: {}, avatarUrl: {}", userId, avatarUrl, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "批量更新用户信息", description = "根据用户ID批量更新用户信息（昵称、邮箱、头像）")
    @PutMapping("/users/{userId}/profile")
    public CommonResult<?> updateUserProfile(
            @PathVariable Long userId,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String avatarUrl) {
        try {
            int result = userService.updateUserProfile(userId, nickname, email, avatarUrl);
            if (result > 0) {
                return CommonResult.success("用户信息更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "用户信息更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("批量更新用户信息失败, userId: {}, nickname: {}, email: {}", userId, nickname, email, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除用户", description = "根据用户ID删除指定用户")
    @DeleteMapping("/users/{userId}")
    public CommonResult<?> deleteUser(@PathVariable Long userId) {
        try {
            int result = userService.deleteUser(userId);
            if (result > 0) {
                return CommonResult.success("用户删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "用户删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除用户失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}