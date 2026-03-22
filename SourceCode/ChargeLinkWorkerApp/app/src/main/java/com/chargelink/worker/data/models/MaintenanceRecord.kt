package com.chargelink.worker.data.models

data class MaintenanceRecord(
    val id: String,
    val workOrderId: String,
    val stationName: String,
    val deviceInfo: String,
    val completedAt: String,
    val earnings: Int,
    val status: MaintenanceStatus
)

enum class MaintenanceStatus {
    SUCCESS,
    FAILED
}

