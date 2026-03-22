package com.chargelink.worker.data.api

import com.chargelink.worker.data.models.*

/**
 * 通用 API 响应模型，对齐后端 CommonResult<T>
 * code: 状态码（200 成功）
 * msg: 文本消息
 * data: 实际数据
 */
data class ApiResponse<T>(
    val code: Int,
    val msg: String?,
    val data: T?
)

/**
 * 后端返回的运维人员信息 DTO，可与 UI 层的 UserProfile 做适配
 * 对应后端 OperationStaff
 */
data class OperationStaffDto(
    val staffId: Long,
    val name: String,
    val phoneNumber: String,
    val employeeId: String?,
    val assignedZone: String?,
    val avatarUrl: String?,
    val accountStatus: String?,
    val createdTime: String?
)

/**
 * 工单 DTO，对应后端 WorkOrder
 */
data class WorkOrderDto(
    val workOrderId: Long,
    val stationId: Long?,
    val stationName: String? = null,      // 站点名称 ✅
    val stationAddress: String? = null,   // 站点地址 ✅
    val deviceId: Long?,
    val deviceType: String?,              // 设备类型 ✅
    val title: String,
    val description: String,
    val orderType: String,
    val status: String,
    val staffId: Long?,
    val deadline: String?, // 使用字符串格式 yyyy-MM-dd HH:mm:ss
    val createdTime: String? = null,  // 创建时间
    val lastUpdated: String? = null   // 最后更新时间（完成时间）
)

/**
 * 站点 DTO，对应后端 ChargingStation
 */
data class ChargingStationDto(
    val stationId: Long,
    val stationName: String,
    val locationAddress: String,
    val gpsCoordinates: String
)

/**
 * 充电桩 DTO
 */
data class ChargingPileDto(
    val deviceId: Long,
    val stationId: Long,
    val deviceName: String?,
    val pileType: String?,
    val powerLevel: Double?,
    val status: String?,
    val qrcode: String?,
    val lastMaintenanceDate: String?,
    val cumulativeUsageHours: Double?,
    val currentChargingKw: Double?,
    val createdTime: String?,
    val lastUpdated: String?
)

/**
 * 换电柜 DTO
 */
data class BatterySwapCabinetDto(
    val deviceId: Long,
    val stationId: Long,
    val deviceName: String?,
    val status: String?,
    val qrcode: String?,
    val totalSlots: Int?,
    val availableSlots: Int?,
    val lastRestockTime: String?,
    val createdTime: String?,
    val lastUpdated: String?
)

/**
 * 电池存放记录 DTO
 */
data class BatteryStorageRecordDto(
    val recordId: Long,
    val slotId: Long,
    val batteryId: Long,
    val storedTime: String?,
    val removedTime: String?,
    val storageDuration: Long?
)

/**
 * 槽位 DTO
 */
data class SlotDto(
    val slotId: Long,
    val cabinetId: Long,
    val slotNumber: Int?,
    val slotType: String?,
    val slotStatus: String?,
    val doorLockStatus: String?
)

/**
 * 反馈 DTO，对应后端 Feedback
 */
data class FeedbackDto(
    val feedbackId: Long,
    val userId: Long?,
    val feedbackType: String?,
    val title: String?,
    val description: String?,
    val contactInfo: String?,
    val imageUrls: String?,  // 图片URL列表，逗号分隔
    val orderNo: String?,
    val status: String?,
    val createdTime: String?
)

// ====== DTO -> UI 模型的简单映射扩展函数 ======

fun OperationStaffDto.toUserProfile(): UserProfile =
    UserProfile(
        id = staffId.toString(),
        name = name,
        phone = phoneNumber,
        email = "", // 后端暂未提供邮箱字段
        employeeId = employeeId ?: staffId.toString(),
        joinDate = createdTime ?: ""
    )

fun WorkOrderDto.toWorkOrder(): WorkOrder =
    WorkOrder(
        id = workOrderId.toString(),
        title = title,
        stationId = (stationId ?: 0L).toString(),
        stationName = stationName ?: "站点 ${stationId ?: "-"}",  // ✅ 使用后端返回的站点名称
        staffId = staffId,        // 传递 staffId 字段
        deviceType = when ((deviceType ?: orderType).lowercase()) {  // ✅ 优先使用deviceType字段
            "charger", "charging_pile" -> DeviceType.CHARGER
            "cabinet" -> DeviceType.CABINET
            "battery" -> DeviceType.BATTERY
            else -> DeviceType.CHARGER  // 其他都表示"充电桩"
        },
        deviceNumber = deviceId?.toString() ?: "未知设备",
        description = description,
        createdAt = createdTime ?: "",  // 使用后端返回的创建时间
        deadline = deadline ?: "",
        status = when (status.lowercase()) {
            "completed" -> WorkOrderStatus.SUCCESS  // completed表示"已处理"
            else -> WorkOrderStatus.PENDING  // 其他都表示"待处理"
        },
        lastUpdated = lastUpdated,  // 最后更新时间（完成时间）
        amount = 0,
        distance = 0.0
    )

fun ChargingStationDto.toStation(workOrderCount: Int = 0): Station {
    // 安全解析GPS坐标，处理可能的格式问题
    val coordinates = try {
        when {
            gpsCoordinates.isBlank() -> Pair(0.0, 0.0)
            gpsCoordinates.contains(",") -> {
                val parts = gpsCoordinates.trim().split(",")
                if (parts.size >= 2) {
                    val lng = parts[0].trim().toDoubleOrNull() ?: 0.0
                    val lat = parts[1].trim().toDoubleOrNull() ?: 0.0
                    // 验证坐标是否在中国境内合理范围内
                    if (lng in 70.0..140.0 && lat in 10.0..60.0) {
                        Pair(lng, lat)
                    } else {
                        Pair(0.0, 0.0)
                    }
                } else {
                    Pair(0.0, 0.0)
                }
            }
            else -> Pair(0.0, 0.0)
        }
    } catch (e: Exception) {
        Pair(0.0, 0.0)
    }

    return Station(
        id = stationId.toString(),
        name = stationName,
        address = locationAddress,
        latitude = coordinates.second,  // lat
        longitude = coordinates.first,   // lng
        workOrderCount = workOrderCount
    )
}


