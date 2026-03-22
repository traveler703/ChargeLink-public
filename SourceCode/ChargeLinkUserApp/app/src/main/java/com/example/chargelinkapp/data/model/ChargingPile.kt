package com.example.chargelinkapp.data.model

/**
 * 充电桩数据模型
 */
data class ChargingPile(
    val id: String,
    val status: ChargingPileStatus,
    val power: String, // 功率，如 "7kW"
    val type: String, // 接口类型，如 "国标"、"欧标"
    val price: Double, // 单价（元/度）
    val rating: Double, // 评分
    val remainingTime: Int? = null // 剩余时间（分钟），仅在充电中时有效
)

/**
 * 充电桩状态
 */
enum class ChargingPileStatus {
    AVAILABLE,  // 空闲
    CHARGING,   // 充电中
    FAULT,      // 故障
    OFFLINE     // 离线
}

