package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 订单数据模型 - 统一订单列表API返回格式
 */
data class Order(
    @SerializedName("orderId")
    val orderId: String,

    @SerializedName("rawOrderId")
    val rawOrderId: Long?,
    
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
    
    @SerializedName("paymentId")
    val paymentId: Long?,

    // 充电桩编号（充电订单专用）
    @SerializedName("pileId")
    val pileId: Long? = null,

    // 电池编号（换电订单专用）
    @SerializedName("batteryId")
    val batteryId: Long? = null,

    // 消耗电量（充电订单）
    @SerializedName("powerUsed")
    val powerUsed: Double? = null,

    // 计价策略ID
    @SerializedName("policyId")
    val policyId: Long? = null,

    // 计价策略详情（后端可选返回）
    @SerializedName("priceStrategy")
    val priceStrategy: PriceStrategy? = null,

    // 支付完成时间（支付时间）
    @SerializedName("paymentFinishTime")
    val paymentFinishTime: String? = null,

    // 支付方式（支付宝/套餐）
    @SerializedName("paymentMethod")
    val paymentMethod: String? = null
)

/**
 * 计价策略简要信息
 */
data class PriceStrategy(
    @SerializedName("policyId")
    val policyId: Long,

    @SerializedName("policyName")
    val policyName: String? = null,

    @SerializedName("description")
    val description: String? = null,
    
    @SerializedName("ruleDefinition")
    val ruleDefinition: String? = null
)

