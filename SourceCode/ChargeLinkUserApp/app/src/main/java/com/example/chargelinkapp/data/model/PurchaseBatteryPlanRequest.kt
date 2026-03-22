package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 购买换电套餐请求
 */
data class PurchaseBatteryPlanRequest(
    @SerializedName("userId")
    val userId: Long,
    
    @SerializedName("batteryPlanId")
    val batteryPlanId: Long
)

