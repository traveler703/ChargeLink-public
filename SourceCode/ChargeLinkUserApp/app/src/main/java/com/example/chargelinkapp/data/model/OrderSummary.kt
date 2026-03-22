package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 订单列表摘要数据模型 - 轻量级接口返回格式
 * 只包含列表页展示所需的基本信息，不包含计费策略详情等重数据
 */
data class OrderSummary(
    @SerializedName("orderId")
    val orderId: String,

    @SerializedName("serviceType")
    val serviceType: String, // "swap" 或 "recharge"

    @SerializedName("serviceTypeName")
    val serviceTypeName: String, // "换电" 或 "充电"

    @SerializedName("orderStatus")
    val orderStatus: String, // "charging", "completed", "pending_payment" 等

    @SerializedName("orderStatusName")
    val orderStatusName: String, // "进行中", "已完成", "待支付" 等

    @SerializedName("locationName")
    val locationName: String,

    @SerializedName("locationAddress")
    val locationAddress: String,

    @SerializedName("startTime")
    val startTime: String,

    @SerializedName("endTime")
    val endTime: String?,

    @SerializedName("amount")
    val amount: Double,

    @SerializedName("paid")
    val paid: Boolean
)

