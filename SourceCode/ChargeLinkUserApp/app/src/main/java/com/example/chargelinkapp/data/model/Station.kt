package com.example.chargelinkapp.data.model

/**
 * 充电站数据模型
 */
data class Station(
    val id: Int,
    val name: String,
    val lat: Double,
    val lng: Double,
    val type: StationType,
    val status: StationStatus,
    val address: String,
    val distance: Int, // 距离（米）
    val chargingAvailable: String? = null, // 充电桩可用数量，格式："3/5"
    val swapAvailable: String? = null, // 换电柜可用数量，格式："5/10"
    val chargingPrice: Double? = null, // 充电单价（元/度）
    val swapPrice: Double? = null, // 换电单价（元/次）
    val availableCount: Int = 0, // 可用数量
    val totalCount: Int = 0 // 总数量
)

/**
 * 站点类型
 */
enum class StationType {
    CHARGING,   // 充电桩
    SWAP,       // 换电柜
    INTEGRATED  // 综合站（既是充电桩又是换电柜）
}

/**
 * 站点状态
 */
enum class StationStatus {
    AVAILABLE, // 空闲
    OCCUPIED,  // 占用中
    FAULT      // 故障
}

