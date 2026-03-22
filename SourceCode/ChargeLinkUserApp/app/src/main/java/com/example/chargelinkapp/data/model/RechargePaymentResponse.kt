package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 充电订单支付响应
 */
data class RechargePaymentResponse(
    @SerializedName("orderId")
    val orderId: Long,
    
    @SerializedName("payUrl")
    val payUrl: String,
    
    @SerializedName("amount")
    val amount: Double
)
