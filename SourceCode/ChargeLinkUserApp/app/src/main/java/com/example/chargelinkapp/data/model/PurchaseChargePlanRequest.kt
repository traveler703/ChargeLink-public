package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 购买充电套餐请求
 */
data class PurchaseChargePlanRequest(
    @SerializedName("userId")
    val userId: Long,
    
    @SerializedName("chargePlanId")
    val chargePlanId: Long
)

