package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 说明实体类的整体用途
@Schema(description = "任务实体类，对应数据库中的 task 表，存储任务的基本信息")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Task {
    // 字段说明：主键ID，示例值，是否必填
    @Schema(description = "任务ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    // 任务名称，示例值
    @Schema(description = "任务名称（不可为空）", example = "开发用户个人中心页面")
    private String name;

    // 任务完成状态，用布尔值说明含义，示例值
    @Schema(description = "任务完成状态：true表示已完成，false表示未完成", example = "false")
    private Boolean completed;
}