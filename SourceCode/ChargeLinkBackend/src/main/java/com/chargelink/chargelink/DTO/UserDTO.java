package com.chargelink.chargelink.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;           // 对应后端的userId
    private String name;       // 对应后端的nickname或realName
    private String phone;      // 对应后端的phoneNumber
    private String email;      // 对应后端的email
    private String level;      // 对应后端的membershipLevel（需要转换）
    private String createTime; // 对应后端的createdTime（需要格式化）
    private String avatarUrl;  // 对应后端的avatarUrl
    private BigDecimal currentPoints;  // 当前积分
}