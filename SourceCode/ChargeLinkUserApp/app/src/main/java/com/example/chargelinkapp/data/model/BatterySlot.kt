package com.example.chargelinkapp.data.model

/**
 * 电池仓位数据模型
 */
data class BatterySlot(
    val id: String,
    val position: String, // 仓位位置，如 "A01"
    val status: BatterySlotStatus,
    val health: Int? = null, // 电池健康度（0-100），仅在满电时有效
    val range: Int? = null, // 预计可用里程（km），仅在满电时有效
    val remainingTime: Int? = null, // 剩余充电时间（分钟），仅在充电中时有效
    val cabinetId: Long? = null,
    val cabinetName: String? = null
)

/**
 * 电池仓位状态
 */
enum class BatterySlotStatus {
    FULL,      // 满电
    CHARGING,  // 充电中
    EMPTY,     // 空仓
    FAULT      // 故障
}

/**
 * 换电柜详情（包含槽位列表）
 */
data class BatteryCabinetDetail(
    val cabinetId: Long,
    val cabinetName: String,
    val status: String,
    val availableSlots: Int?,
    val totalSlots: Int?,
    val slots: List<BatterySlot>
)

