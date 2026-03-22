package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 充电套餐数据模型
 */
data class ChargePlan(
    @SerializedName("planId")
    val planId: Long,
    
    @SerializedName("adminId")
    val adminId: Long,
    
    @SerializedName("planName")
    val planName: String,
    
    @SerializedName("description")
    val description: String?,
    
    @SerializedName("status")
    val status: String, // "ACTIVE" 或 "INACTIVE"
    
    @SerializedName("createdTime")
    val createdTime: String,
    
    @SerializedName("updatedTime")
    val updatedTime: String?,
    
    @SerializedName("durationDays")
    val durationDays: Int,
    
    @SerializedName("price")
    val price: Double
)

/**
 * 换电套餐数据模型
 */
data class BatteryPlan(
    @SerializedName("planId")
    val planId: Long,
    
    @SerializedName("adminId")
    val adminId: Long,
    
    @SerializedName("planName")
    val planName: String,
    
    @SerializedName("batteryTypeId")
    val batteryTypeId: Long?,
    
    @SerializedName("description")
    val description: String?,
    
    @SerializedName("status")
    val status: String, // "active" 或 "inactive"
    
    @SerializedName("createdTime")
    val createdTime: String,
    
    @SerializedName("updatedTime")
    val updatedTime: String?,
    
    @SerializedName("durationDays")
    val durationDays: Int,
    
    @SerializedName("price")
    val price: Double,
    
    @SerializedName("maxSwaps")
    val maxSwaps: Int?,
    
    @SerializedName("planType")
    val planType: String? // "duration" 或其他
)

/**
 * 推荐套餐响应数据模型
 */
data class RecommendedPlansResponse(
    @SerializedName("chargePlans")
    val chargePlans: List<ChargePlan>?,
    
    @SerializedName("batteryPlans")
    val batteryPlans: List<BatteryPlan>?
)

/**
 * 用户订阅数据模型
 */
data class Subscription(
    @SerializedName("subscriptionId")
    val subscriptionId: Long,
    
    @SerializedName("planName")
    val planName: String,
    
    @SerializedName("startTime")
    val startTime: String,
    
    @SerializedName("endTime")
    val endTime: String
)

