package com.example.chargelinkapp.data.repository

import com.example.chargelinkapp.data.api.StationApiService
import com.example.chargelinkapp.data.api.StationDetailApiService
import com.example.chargelinkapp.data.model.Station
import com.example.chargelinkapp.data.model.StationNetworkModel
import com.example.chargelinkapp.data.model.StationStatus
import com.example.chargelinkapp.data.model.StationType
import com.example.chargelinkapp.data.model.ChargingPileNetworkModel
import com.example.chargelinkapp.data.model.BatterySwapCabinetNetworkModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 充电站数据仓库
 */
@Singleton
class StationRepository @Inject constructor(
    private val stationApiService: StationApiService,
    private val stationDetailApiService: StationDetailApiService
) {

    suspend fun getNearbyStations(
        latitude: Double,
        longitude: Double,
        radiusKm: Int
    ): Result<List<Station>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = stationApiService.getNearbyStations(latitude, longitude, radiusKm)
                if (response.isSuccessful) {
                    val stationNetworkModels = response.body()?.data.orEmpty()
                    
                    // 使用coroutineScope并行获取每个站点的详细可用性信息
                    val stations = coroutineScope {
                        stationNetworkModels.map { stationNetworkModel ->
                            async {
                                stationNetworkModel.toStationWithDetails(latitude, longitude)
                            }
                        }.awaitAll().filterNotNull()
                    }
                    
                    Result.success(stations)
                } else {
                    Result.failure(Exception("获取站点失败：${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun searchChargingStations(keyword: String): Result<List<Station>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = stationApiService.searchChargingStations(keyword)
                if (response.isSuccessful) {
                    val stationNetworkModels = response.body()?.data.orEmpty()
                    
                    // 使用coroutineScope并行获取每个站点的详细可用性信息
                    val stations = coroutineScope {
                        stationNetworkModels.map { stationNetworkModel ->
                            async {
                                stationNetworkModel.toStationWithDetails(0.0, 0.0) // 搜索结果不需要距离计算
                            }
                        }.awaitAll().filterNotNull()
                    }
                    
                    Result.success(stations)
                } else {
                    Result.failure(Exception("搜索站点失败：${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun StationNetworkModel.toStation(
        userLat: Double,
        userLng: Double
    ): Station? {
        val (lng, lat) = gpsCoordinates?.split(",")?.mapNotNull { it.trim().toDoubleOrNull() }
            ?.let { coords ->
                if (coords.size == 2) coords[0] to coords[1] else null
            } ?: return null

        val distance = calculateDistanceMeters(userLat, userLng, lat, lng).toInt()

        return Station(
            id = stationId,
            name = stationName ?: "未命名站点",
            lat = lat,
            lng = lng,
            type = mapStationType(stationType),
            status = mapStationStatus(status),
            address = buildString {
                locationAddress?.let { append(it) }
                if (isNotEmpty()) return@buildString
                val parts = listOfNotNull(country, province, district).filter { it.isNotBlank() }
                append(parts.joinToString(" "))
            },
            distance = distance,
            chargingAvailable = null,
            swapAvailable = null,
            chargingPrice = null,
            swapPrice = null,
            availableCount = 0,
            totalCount = 0
        )
    }

    /**
     * 转换网络模型为Station对象，并获取详细的可用性信息
     */
    private suspend fun StationNetworkModel.toStationWithDetails(
        userLat: Double,
        userLng: Double
    ): Station? {
        val (lng, lat) = gpsCoordinates?.split(",")?.mapNotNull { it.trim().toDoubleOrNull() }
            ?.let { coords ->
                if (coords.size == 2) coords[0] to coords[1] else null
            } ?: return null

        val distance = calculateDistanceMeters(userLat, userLng, lat, lng).toInt()
        val stationType = mapStationType(stationType)
        
        // 获取充电桩信息
        var chargingAvailable: String? = null
        var chargingTotalCount = 0
        var chargingAvailableCount = 0
        
        if (stationType == StationType.CHARGING || stationType == StationType.INTEGRATED) {
            try {
                val chargingPilesResponse = stationDetailApiService.getChargingPilesByStationId(stationId.toLong())
                if (chargingPilesResponse.isSuccessful) {
                    val chargingPiles = chargingPilesResponse.body()?.data.orEmpty()
                    chargingTotalCount = chargingPiles.size
                    chargingAvailableCount = chargingPiles.count { it.status?.lowercase() == "available" }
                    chargingAvailable = "$chargingAvailableCount/$chargingTotalCount"
                }
            } catch (e: Exception) {
                // 忽略获取充电桩信息时的错误，继续处理换电柜信息
            }
        }
        
        // 获取换电柜信息
        var swapAvailable: String? = null
        var swapTotalCount = 0
        var swapAvailableCount = 0
        
        if (stationType == StationType.SWAP || stationType == StationType.INTEGRATED) {
            try {
                val swapCabinetsResponse = stationDetailApiService.getBatterySwapCabinetsByStationId(stationId.toLong())
                if (swapCabinetsResponse.isSuccessful) {
                    val swapCabinets = swapCabinetsResponse.body()?.data.orEmpty()
                    swapTotalCount = swapCabinets.sumOf { it.totalSlots ?: 0 }
                    swapAvailableCount = swapCabinets.sumOf { it.availableSlots ?: 0 }
                    swapAvailable = "$swapAvailableCount/$swapTotalCount"
                }
            } catch (e: Exception) {
                // 忽略获取换电柜信息时的错误
            }
        }
        
        // 根据站点类型确定显示的可用性信息
        val (availableCount, totalCount) = when (stationType) {
            StationType.CHARGING -> chargingAvailableCount to chargingTotalCount
            StationType.SWAP -> swapAvailableCount to swapTotalCount
            StationType.INTEGRATED -> {
                // 综合站显示两种服务的总和
                (chargingAvailableCount + swapAvailableCount) to (chargingTotalCount + swapTotalCount)
            }
        }

        return Station(
            id = stationId,
            name = stationName ?: "未命名站点",
            lat = lat,
            lng = lng,
            type = stationType,
            status = mapStationStatus(status),
            address = buildString {
                locationAddress?.let { append(it) }
                if (isNotEmpty()) return@buildString
                val parts = listOfNotNull(country, province, district).filter { it.isNotBlank() }
                append(parts.joinToString(" "))
            },
            distance = distance,
            chargingAvailable = chargingAvailable,
            swapAvailable = swapAvailable,
            chargingPrice = null, // 暂时不获取价格信息
            swapPrice = null,     // 暂时不获取价格信息
            availableCount = availableCount,
            totalCount = totalCount
        )
    }

    private fun mapStationType(type: String?): StationType {
        return when (type?.lowercase()) {
            "swap", "swap_only" -> StationType.SWAP
            "integrated" -> StationType.INTEGRATED
            "charging_only" -> StationType.CHARGING
            else -> StationType.CHARGING
        }
    }

    private fun mapStationStatus(status: String?): StationStatus {
        return when (status?.lowercase()) {
            "operational", "open", "available" -> StationStatus.AVAILABLE
            "maintenance", "fault" -> StationStatus.FAULT
            else -> StationStatus.OCCUPIED
        }
    }

    private fun calculateDistanceMeters(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Double {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLng / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }
}
