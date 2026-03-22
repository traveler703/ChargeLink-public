package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 充电订单数据模型
 */
data class RechargeOrder(
    @SerializedName("orderId")
    val orderId: Long,
    
    @SerializedName("userId")
    val userId: Long,
    
    @SerializedName("pileId")
    val pileId: Long,
    
    @SerializedName("policyId")
    val policyId: Long? = null,
    
    @SerializedName("startTime")
    val startTime: String,
    
    @SerializedName("endTime")
    val endTime: String? = null,
    
    @SerializedName("powerUsed")
    val powerUsed: Double? = null,
    
    @SerializedName("totalAmount")
    val totalAmount: Double? = null,
    
    @SerializedName("orderStatus")
    val orderStatus: OrderStatus,
    
    @SerializedName("createdTime")
    val createdTime: String
)

/**
 * 订单状态
 */
enum class OrderStatus {
    @SerializedName("charging")
    CHARGING,           // 正在充电
    
    @SerializedName("pending_payment")
    PENDING_PAYMENT,    // 完成充电但尚未支付
    
    @SerializedName("completed")
    COMPLETED           // 完成支付
}

