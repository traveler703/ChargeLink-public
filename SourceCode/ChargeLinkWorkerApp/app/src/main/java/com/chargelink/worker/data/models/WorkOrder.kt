package com.chargelink.worker.data.models

data class WorkOrder(
    val id: String,
    val title: String,
    val stationId: String,
    val stationName: String,
    val staffId: Long?,  // 添加 staffId 字段用于过滤
    val deviceType: DeviceType,
    val deviceNumber: String,
    val description: String,
    val createdAt: String,
    val deadline: String,
    val status: WorkOrderStatus,
    val partsRequest: String? = null,
    val lastUpdated: String? = null,  // 最后更新时间（完成时间）
    val amount: Int,
    val distance: Double
)

enum class DeviceType {
    CHARGER,    // 充电桩
    BATTERY,    // 电池
    CABINET     // 换电柜
}

enum class WorkOrderStatus {
    PENDING,        // 待处理
    SUCCESS,        // 维修成功
    FAILED,         // 维修失败
    PARTS_NEEDED    // 需要零部件
}

