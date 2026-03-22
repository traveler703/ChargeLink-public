package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 测试支付URL响应（H5支付，可在浏览器打开）
 */
data class TestPaymentOrderUrlResponse(
    @SerializedName("payUrl")
    val payUrl: String,
    
    @SerializedName("outTradeNo")
    val outTradeNo: String,
    
    @SerializedName("amount")
    val amount: String,
    
    @SerializedName("message")
    val message: String
)

