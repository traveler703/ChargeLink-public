package com.chargelink.chargelink.DTO;

import com.chargelink.chargelink.domain.Payment;
import com.chargelink.chargelink.domain.Subscription;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "用户购买换电套餐返回体")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseBatteryPlanResponse {

    @Schema(description = "生成的订阅信息")
    private Subscription subscription;

    @Schema(description = "支付记录")
    private Payment payment;

    @Schema(description = "支付宝支付URL（H5支付，可在浏览器中打开）")
    private String payUrl;
}












