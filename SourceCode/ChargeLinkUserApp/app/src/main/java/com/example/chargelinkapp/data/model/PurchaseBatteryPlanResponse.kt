package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 购买换电套餐响应
 */
data class PurchaseBatteryPlanResponse(
    @SerializedName("subscription")
    val subscription: SubscriptionDetail,
    
    @SerializedName("payment")
    val payment: PaymentDetail,
    
    @SerializedName("payUrl")
    val payUrl: String // 支付宝支付URL（H5支付，可在浏览器中打开）
)

