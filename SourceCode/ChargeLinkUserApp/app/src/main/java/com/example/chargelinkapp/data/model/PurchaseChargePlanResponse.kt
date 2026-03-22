package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 购买充电套餐响应
 */
data class PurchaseChargePlanResponse(
    @SerializedName("subscription")
    val subscription: SubscriptionDetail,
    
    @SerializedName("payment")
    val payment: PaymentDetail,
    
    @SerializedName("payUrl")
    val payUrl: String // 支付宝支付URL（H5支付，可在浏览器中打开）
)

/**
 * 订阅详情
 */
data class SubscriptionDetail(
    @SerializedName("subscriptionId")
    val subscriptionId: Long,
    
    @SerializedName("userId")
    val userId: Long,
    
    @SerializedName("subscriptionType")
    val subscriptionType: String,
    
    @SerializedName("chargePlanId")
    val chargePlanId: Long?,
    
    @SerializedName("batteryPlanId")
    val batteryPlanId: Long?,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("startTime")
    val startTime: String?,
    
    @SerializedName("endTime")
    val endTime: String?
)

/**
 * 支付详情
 */
data class PaymentDetail(
    @SerializedName("paymentId")
    val paymentId: Long,
    
    @SerializedName("userId")
    val userId: Long,
    
    @SerializedName("type")
    val type: String,
    
    @SerializedName("relatedId")
    val relatedId: Long,
    
    @SerializedName("amount")
    val amount: Double,
    
    @SerializedName("createdTime")
    val createdTime: String
)

