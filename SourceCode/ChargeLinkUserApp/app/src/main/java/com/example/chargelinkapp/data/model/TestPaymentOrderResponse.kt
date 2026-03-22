package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 测试支付订单响应
 */
data class TestPaymentOrderResponse(
    @SerializedName("payOrderString")
    val payOrderString: String,
    
    @SerializedName("outTradeNo")
    val outTradeNo: String,
    
    @SerializedName("amount")
    val amount: String,
    
    @SerializedName("message")
    val message: String
)




