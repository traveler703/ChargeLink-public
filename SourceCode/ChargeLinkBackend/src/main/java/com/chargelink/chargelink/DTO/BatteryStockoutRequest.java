package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "电池出库入柜请求DTO")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatteryStockoutRequest {
    
    @Schema(description = "操作人员ID（Operation Staff ID）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long operationStaffId;

    @Schema(description = "电池ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long batteryId;

    @Schema(description = "槽位ID（Slot ID）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long slotId;
}

