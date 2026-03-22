package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "槽位实体类，对应数据库中的 Slot 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Slot {
    
    @Schema(description = "槽位ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long slotId;

    @Schema(description = "所属换电柜ID", example = "1")
    private Long cabinetId;

    @Schema(description = "槽位编号", example = "1")
    private Integer slotNumber;

    @Schema(description = "槽位类型", example = "standard")
    private String slotType;

    @Schema(description = "槽位状态", example = "available")
    private String slotStatus;

    @Schema(description = "门锁状态", example = "locked")
    private String doorLockStatus;
}