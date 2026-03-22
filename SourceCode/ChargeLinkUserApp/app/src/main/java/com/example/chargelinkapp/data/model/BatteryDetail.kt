package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

data class BatteryDetail(
    @SerializedName("batteryId")
    val batteryId: Long,
    
    @SerializedName("batteryTypeId")
    val batteryTypeId: Long?,
    
    @SerializedName("batteryType")
    val batteryType: String,
    
    @SerializedName("manufactureDate")
    val manufactureDate: String,
    
    @SerializedName("purchaseDate")
    val purchaseDate: String,
    
    @SerializedName("initialCapacity")
    val initialCapacity: Int,
    
    @SerializedName("currentHealthPercentage")
    val currentHealthPercentage: Int,
    
    @SerializedName("totalCycles")
    val totalCycles: Int,
    
    @SerializedName("lastCycleIncrementTime")
    val lastCycleIncrementTime: String?,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("lastMaintenanceDate")
    val lastMaintenanceDate: String?
) {
    // 兼容性属性，用于UI显示
    val id: Long get() = batteryId
    val health: Int get() = currentHealthPercentage
    val batteryCode: String get() = batteryType // 使用电池类型作为电池编码显示
    val estimatedRange: Double get() = (initialCapacity * currentHealthPercentage / 100.0 * 2.0) // 估算里程，假设每Ah约2km
}