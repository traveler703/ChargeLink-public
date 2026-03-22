package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "电池类型实体类，对应数据库中的 battery_type 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatteryType {
    
    @Schema(description = "电池类型ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "电池类型名称", example = "锂电池48V20Ah", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;
}

