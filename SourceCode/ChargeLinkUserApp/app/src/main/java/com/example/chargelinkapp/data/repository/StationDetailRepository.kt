package com.example.chargelinkapp.data.repository

import com.example.chargelinkapp.data.api.StationDetailApiService
import com.example.chargelinkapp.data.model.BatteryCabinetDetail
import com.example.chargelinkapp.data.model.BatteryDetail
import com.example.chargelinkapp.data.model.BatterySlot
import com.example.chargelinkapp.data.model.BatterySlotStatus
import com.example.chargelinkapp.data.model.BatterySwapCabinetNetworkModel
import com.example.chargelinkapp.data.model.ChargingPile
import com.example.chargelinkapp.data.model.ChargingPileNetworkModel
import com.example.chargelinkapp.data.model.ChargingPileStatus
import com.example.chargelinkapp.data.model.SlotNetworkModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 站点详情数据仓库
 * 接入后端真实接口
 */
@Singleton
class StationDetailRepository @Inject constructor(
    private val api: StationDetailApiService
) {

    /**
     * 获取站点下的充电桩
     */
    suspend fun getChargingPiles(stationId: Int): Result<List<ChargingPile>> {
        return withContext(Dispatchers.IO) {
            try {
                val resp = api.getChargingPilesByStationId(stationId.toLong())
                if (resp.isSuccessful) {
                    val list = resp.body()?.data.orEmpty().map { it.toChargingPile() }
                    Result.success(list)
                } else {
                    Result.failure(Exception("获取充电桩失败：${resp.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * 获取站点下所有换电柜及其槽位
     */
    suspend fun getBatteryCabinets(stationId: Int): Result<List<BatteryCabinetDetail>> {
        return withContext(Dispatchers.IO) {
            try {
                val cabinetsResp = api.getBatterySwapCabinetsByStationId(stationId.toLong())
                if (!cabinetsResp.isSuccessful) {
                    return@withContext Result.failure(
                        Exception("获取换电柜失败：${cabinetsResp.code()}")
                    )
                }
                val cabinets = cabinetsResp.body()?.data.orEmpty()

                val cabinetDetails = coroutineScope {
                    cabinets.map { cabinet ->
                        async {
                            val slots = cabinet.deviceId?.let { cabinetId ->
                                val slotsResp = api.getSlotsByCabinetId(cabinetId)
                                if (slotsResp.isSuccessful) {
                                    slotsResp.body()?.data.orEmpty()
                                        .map { it.toBatterySlot(cabinetId, cabinet.deviceName) }
                                } else {
                                    emptyList()
                                }
                            } ?: emptyList()
                            cabinet.toCabinetDetail(slots)
                        }
                    }.map { it.await() }
                }

                Result.success(cabinetDetails)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun ChargingPileNetworkModel.toChargingPile(): ChargingPile {
        val statusEnum = when (status?.lowercase()) {
            "available" -> ChargingPileStatus.AVAILABLE
            "charging" -> ChargingPileStatus.CHARGING
            "fault" -> ChargingPileStatus.FAULT
            else -> ChargingPileStatus.OFFLINE
        }
        val powerText = powerLevel?.let { "${it}kW" } ?: "–"
        val idText = deviceName ?: deviceId?.toString() ?: "未知设备"

        return ChargingPile(
            id = idText,
            status = statusEnum,
            power = powerText,
            type = pileType ?: "未知",
            // 后端暂未提供价格与评分，这里给一个占位值，UI 仍可正常显示
            price = 0.0,
            rating = 4.5,
            remainingTime = null
        )
    }

    private fun SlotNetworkModel.toBatterySlot(
        cabinetId: Long?,
        cabinetName: String?
    ): BatterySlot {
        val statusEnum = when (slotStatus?.lowercase()) {
            "occupied", "full" -> BatterySlotStatus.FULL      // 有电池
            "charging" -> BatterySlotStatus.CHARGING          // 充电中
            "available" -> BatterySlotStatus.EMPTY            // 空着
            "fault" -> BatterySlotStatus.FAULT                // 故障
            else -> BatterySlotStatus.EMPTY
        }
        val pos = slotNumber?.let { "S$it" } ?: "未知"
        val idText = slotId?.toString() ?: pos

        return BatterySlot(
            id = idText,
            position = pos,
            status = statusEnum,
            health = null,
            range = null,
            remainingTime = null,
            cabinetId = cabinetId,
            cabinetName = cabinetName
        )
    }

    private fun BatterySwapCabinetNetworkModel.toCabinetDetail(
        slots: List<BatterySlot>
    ): BatteryCabinetDetail {
        val id = deviceId ?: -1L
        return BatteryCabinetDetail(
            cabinetId = id,
            cabinetName = deviceName ?: "换电柜$id",
            status = status ?: "unknown",
            availableSlots = availableSlots,
            totalSlots = totalSlots,
            slots = slots
        )
    }

    /**
     * 根据槽位ID获取电池ID
     */
    suspend fun getBatteryIdBySlotId(slotId: Long): Result<Long> {
        return withContext(Dispatchers.IO) {
            try {
                val resp = api.getBatteryIdBySlotId(slotId)
                if (resp.isSuccessful) {
                    val batteryId = resp.body()?.data ?: -1L
                    Result.success(batteryId)
                } else {
                    Result.failure(Exception("获取电池ID失败：${resp.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * 根据电池ID获取电池详情
     */
    suspend fun getBatteryById(batteryId: Long): Result<BatteryDetail> {
        return withContext(Dispatchers.IO) {
            try {
                val resp = api.getBatteryById(batteryId)
                if (resp.isSuccessful) {
                    val batteryDetail = resp.body()?.data
                        ?: return@withContext Result.failure(Exception("电池详情为空"))
                    Result.success(batteryDetail)
                } else {
                    Result.failure(Exception("获取电池详情失败：${resp.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}

