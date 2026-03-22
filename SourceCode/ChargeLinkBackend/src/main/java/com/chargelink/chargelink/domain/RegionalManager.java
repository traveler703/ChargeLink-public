package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Schema(description = "区域管理员实体类，对应数据库中的 RegionalManager 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegionalManager {

    @Schema(description = "管理员ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long adminId;

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "手机号", example = "13800138000")
    private String phoneNumber;

    @Schema(description = "邮箱地址", example = "zhangsan@example.com")
    private String email;

    @Schema(description = "密码哈希", example = "hashed_password")
    private String passwordHash;

    @Schema(description = "员工ID", example = "EMP001")
    private String employeeId;

    @Schema(description = "管理区域", example = "北京市海淀区")
    private String managedZone;

    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "账户状态", example = "active")
    private String accountStatus;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;
}