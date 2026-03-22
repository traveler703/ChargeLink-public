package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 换电订单数据模型
 */
data class SwapOrder(
    @SerializedName("orderId")
    val orderId: Long,
    
    @SerializedName("userId")
    val userId: Long,
    
    @SerializedName("batteryId")
    val batteryId: Long,
    
    @SerializedName("policyId")
    val policyId: Long? = null,
    
    @SerializedName("batteryPlanId")
    val batteryPlanId: Long? = null,
    
    @SerializedName("swapType")
    val swapType: String,
    
    @SerializedName("startTime")
    val startTime: String,
    
    @SerializedName("endTime")
    val endTime: String? = null,
    
    @SerializedName("beginBatteryHealth")
    val beginBatteryHealth: Int,
    
    @SerializedName("afterBatteryHealth")
    val afterBatteryHealth: Int? = null,
    
    @SerializedName("totalAmount")
    val totalAmount: Double,
    
    @SerializedName("orderStatus")
    val orderStatus: SwapOrderStatus
)

/**
 * 换电订单状态
 */
enum class SwapOrderStatus {
    @SerializedName("charging")
    CHARGING,      // 使用中
    
    @SerializedName("completed")
    COMPLETED      // 已完成
}

/**
 * 槽位信息数据模型
 */
data class BatterySlotInfo(
    @SerializedName("slotId")
    val slotId: Long,
    
    @SerializedName("cabinetId")
    val cabinetId: Long,
    
    @SerializedName("slotNumber")
    val slotNumber: Int,
    
    @SerializedName("slotType")
    val slotType: String,
    
    @SerializedName("slotStatus")
    val slotStatus: SlotStatus,
    
    @SerializedName("doorLockStatus")
    val doorLockStatus: String
)

/**
 * 槽位状态
 */
enum class SlotStatus {
    @SerializedName("available")
    AVAILABLE,     // 空闲
    
    @SerializedName("occupied")
    OCCUPIED,      // 有电池
    
    @SerializedName("suspended")
    SUSPENDED      // 暂停使用
}

