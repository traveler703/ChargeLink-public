package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "用户购买换电套餐请求体")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseBatteryPlanRequest {

    @Schema(description = "用户ID", example = "2001", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "换电套餐ID", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long batteryPlanId;
}












