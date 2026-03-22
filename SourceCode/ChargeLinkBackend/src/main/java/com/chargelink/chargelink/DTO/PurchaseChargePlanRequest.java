package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "用户购买充电套餐请求体")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseChargePlanRequest {

    @Schema(description = "用户ID", example = "2001", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "充电套餐ID", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long chargePlanId;
}

