package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "运维人员实体类，对应数据库中的 OperationStaff 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OperationStaff {
    
    @Schema(description = "运维人员ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long staffId;

    @Schema(description = "姓名", example = "李四")
    private String name;

    @Schema(description = "手机号", example = "13900139000")
    private String phoneNumber;

    @Schema(description = "密码哈希", example = "hashed_password")
    private String passwordHash;

    @Schema(description = "员工ID", example = "OPS001")
    private String employeeId;

    @Schema(description = "分配区域", example = "北京市海淀区")
    private String assignedZone;

    @Schema(description = "工作状态", example = "available")
    private String workStatus;

    @Schema(description = "当前纬度", example = "39.9042")
    private BigDecimal currentLatitude;

    @Schema(description = "当前经度", example = "116.4074")
    private BigDecimal currentLongitude;

    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatarUrl;

    @Schema(description = "账户状态", example = "active")
    private String accountStatus;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;
}