package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

/**
 * 后端 ChargingPile 实体对应的网络模型
 */
data class ChargingPileNetworkModel(
    @SerializedName("deviceId")
    val deviceId: Long?,
    @SerializedName("stationId")
    val stationId: Long?,
    @SerializedName("deviceName")
    val deviceName: String?,
    @SerializedName("pileType")
    val pileType: String?,
    @SerializedName("powerLevel")
    val powerLevel: BigDecimal?,
    @SerializedName("status")
    val status: String?,
    @SerializedName("qrcode")
    val qrcode: String?
)

/**
 * 后端 BatterySwapCabinet 实体对应的网络模型
 */
data class BatterySwapCabinetNetworkModel(
    @SerializedName("deviceId")
    val deviceId: Long?,
    @SerializedName("stationId")
    val stationId: Long?,
    @SerializedName("deviceName")
    val deviceName: String?,
    @SerializedName("status")
    val status: String?,
    @SerializedName("qrcode")
    val qrcode: String?,
    @SerializedName("totalSlots")
    val totalSlots: Int?,
    @SerializedName("availableSlots")
    val availableSlots: Int?
)

/**
 * 后端 Slot 实体对应的网络模型
 */
data class SlotNetworkModel(
    @SerializedName("slotId")
    val slotId: Long?,
    @SerializedName("cabinetId")
    val cabinetId: Long?,
    @SerializedName("slotNumber")
    val slotNumber: Int?,
    @SerializedName("slotType")
    val slotType: String?,
    @SerializedName("slotStatus")
    val slotStatus: String?,
    @SerializedName("doorLockStatus")
    val doorLockStatus: String?
)


