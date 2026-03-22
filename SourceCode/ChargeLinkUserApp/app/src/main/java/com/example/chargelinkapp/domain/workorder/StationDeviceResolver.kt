package com.example.chargelinkapp.domain.workorder

import javax.inject.Inject
import javax.inject.Singleton

data class StationDeviceInfo(
    val stationId: Long,
    val deviceId: Long,
    val deviceType: String
)

/**
 * 预留接口：根据用户填写的地址/站点信息解析需要自动生成工单的设备信息。
 * 当前实现返回 null，后续可接入后端查询。
 */
interface StationDeviceResolver {
    suspend fun resolve(addressOrStation: String?): StationDeviceInfo?
}

@Singleton
class StubStationDeviceResolver @Inject constructor() : StationDeviceResolver {
    override suspend fun resolve(addressOrStation: String?): StationDeviceInfo? = null
}

