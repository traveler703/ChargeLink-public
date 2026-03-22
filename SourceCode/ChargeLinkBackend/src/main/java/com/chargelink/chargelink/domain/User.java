package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "用户实体类，对应数据库中的 User 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    
    @Schema(description = "用户ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "手机号（唯一）", example = "13800138000")
    private String phoneNumber;

    @Schema(description = "邮箱", example = "user@example.com")
    private String email;

    @Schema(description = "密码哈希值")
    private String passwordHash;

    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatarUrl;

    @Schema(description = "昵称", example = "电动车爱好者")
    private String nickname;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "身份证号码", example = "110101199001011234")
    private String idCardNumber;

    @Schema(description = "驾驶证号码", example = "1234567890")
    private String driverLicenseNumber;

    @Schema(description = "车辆信息", example = "小牛电动车 NQi")
    private String vehicleInfo;

    @Schema(description = "会员等级", example = "gold")
    private String membershipLevel;

    @Schema(description = "当前积分", example = "1500.0")
    private BigDecimal currentPoints;

    @Schema(description = "账户状态", example = "active")
    private String accountStatus;

    @Schema(description = "总充电电量(kWh)", example = "50.5")
    private BigDecimal totalChargingKwh;

    @Schema(description = "总换电次数", example = "10")
    private Integer totalSwapCount;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;
}