package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Schema(description = "电池部署记录实体类，对应数据库中的 BatteryDeploymentRecord 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatteryDeploymentRecord {
    
    @Schema(description = "记录ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long recordId;

    @Schema(description = "电池ID", example = "1")
    private Long batteryId;

    @Schema(description = "事件类型", example = "deploy")
    private String eventType;

    @Schema(description = "原状态", example = "in_stock")
    private String fromStatus;

    @Schema(description = "目标状态", example = "in_use")
    private String toStatus;

    @Schema(description = "事件时间")
    private LocalDateTime eventTime;

    @Schema(description = "操作者类型", example = "system")
    private String operatorType;

    @Schema(description = "操作者ID", example = "1")
    private Long operatorId;

    @Schema(description = "备注信息")
    private String notes;
}