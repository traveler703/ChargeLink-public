package com.chargelink.worker.data.repository

import com.chargelink.worker.data.api.*
import com.chargelink.worker.data.models.Station
import com.chargelink.worker.data.models.UserProfile
import com.chargelink.worker.data.models.WorkOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 运维端统一仓库
 * - 负责调用 WorkerApiService
 * - 对错误做简单包装，返回 Result
 */
@Singleton
class WorkerRepository @Inject constructor(
    private val api: WorkerApiService
) {

    /**
     * 登录运维人员
     */
    suspend fun login(phone: String, password: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val resp = api.loginOperationStaff(phone, password)
                if (resp.isSuccessful) {
                    val body = resp.body()
                    if (body?.code == 200) {
                        Result.success(Unit)
                    } else {
                        Result.failure(Exception(body?.msg ?: "登录失败"))
                    }
                } else {
                    Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * 通过手机号获取当前运维人员信息
     */
    suspend fun loadProfileByPhone(phone: String): Result<OperationStaffDto> =
        withContext(Dispatchers.IO) {
            try {
                val resp = api.getAllOperationStaff()
                if (resp.isSuccessful) {
                    val body = resp.body()
                    if (body?.code == 200 && body.data != null) {
                        val staff = body.data.firstOrNull { it.phoneNumber == phone }
                        if (staff != null) {
                            Result.success(staff)
                        } else {
                            Result.failure(Exception("未找到该手机号对应的运维人员"))
                        }
                    } else {
                        Result.failure(Exception(body?.msg ?: "加载运维人员列表失败"))
                    }
                } else {
                    Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * 加载某个运维人员负责的工单（通过 staffId 获取）
     */
    suspend fun loadWorkOrdersForStaff(staffId: Long): Result<List<WorkOrder>> =
        withContext(Dispatchers.IO) {
            try {
                val resp = api.getWorkOrdersByStaffId(staffId)
                if (resp.isSuccessful) {
                    val body = resp.body()
                    if (body?.code == 200 && body.data != null) {
                        Result.success(body.data.map { it.toWorkOrder() })
                    } else {
                        Result.failure(Exception(body?.msg ?: "加载工单失败"))
                    }
                } else {
                    Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * 根据站点ID获取站点详细信息
     */
    suspend fun getStationById(stationId: Long): Result<ChargingStationDto> =
        withContext(Dispatchers.IO) {
            try {
                val resp = api.getChargingStationById(stationId)
                if (resp.isSuccessful) {
                    val body = resp.body()
                    if (body?.code == 200 && body.data != null) {
                        Result.success(body.data)
                    } else {
                        Result.failure(Exception(body?.msg ?: "加载站点信息失败"))
                    }
                } else {
                    Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * 根据设备ID和设备类型查找站点ID
     * 如果stationId为null，需要通过设备ID查找站点
     */
    suspend fun findStationIdByDevice(deviceId: Long, deviceType: String): Result<Long> =
        withContext(Dispatchers.IO) {
            try {
                when (deviceType.lowercase()) {
                    "charger", "charging_pile" -> {
                        // 充电桩：调用 /api/charging-piles/{deviceId}
                        val resp = api.getChargingPileById(deviceId)
                        if (resp.isSuccessful) {
                            val body = resp.body()
                            if (body?.code == 200 && body.data != null) {
                                Result.success(body.data.stationId)
                            } else {
                                Result.failure(Exception(body?.msg ?: "获取充电桩信息失败"))
                            }
                        } else {
                            Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                        }
                    }
                    "cabinet" -> {
                        // 换电柜：调用 /api/battery-swap-cabinets/{deviceId}
                        val resp = api.getBatterySwapCabinetById(deviceId)
                        if (resp.isSuccessful) {
                            val body = resp.body()
                            if (body?.code == 200 && body.data != null) {
                                Result.success(body.data.stationId)
                            } else {
                                Result.failure(Exception(body?.msg ?: "获取换电柜信息失败"))
                            }
                        } else {
                            Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                        }
                    }
                    "battery" -> {
                        // 电池：需要多次调用API
                        // 1. 获取电池存放记录
                        val storageResp = api.getBatteryStorageRecord(deviceId)
                        if (!storageResp.isSuccessful || storageResp.body()?.code != 200) {
                            return@withContext Result.failure(Exception("获取电池存放记录失败"))
                        }
                        val slotId = storageResp.body()?.data?.slotId
                            ?: return@withContext Result.failure(Exception("电池未找到存放记录"))

                        // 2. 获取槽位信息
                        val slotResp = api.getSlotById(slotId)
                        if (!slotResp.isSuccessful || slotResp.body()?.code != 200) {
                            return@withContext Result.failure(Exception("获取槽位信息失败"))
                        }
                        val cabinetId = slotResp.body()?.data?.cabinetId
                            ?: return@withContext Result.failure(Exception("槽位未找到换电柜信息"))

                        // 3. 获取换电柜信息
                        val cabinetResp = api.getBatterySwapCabinetById(cabinetId)
                        if (cabinetResp.isSuccessful) {
                            val body = cabinetResp.body()
                            if (body?.code == 200 && body.data != null) {
                                Result.success(body.data.stationId)
                            } else {
                                Result.failure(Exception(body?.msg ?: "获取换电柜信息失败"))
                            }
                        } else {
                            Result.failure(Exception("网络请求失败: ${cabinetResp.code()} ${cabinetResp.message()}"))
                        }
                    }
                    else -> {
                        // 其他类型默认按充电桩处理
                        val resp = api.getChargingPileById(deviceId)
                        if (resp.isSuccessful) {
                            val body = resp.body()
                            if (body?.code == 200 && body.data != null) {
                                Result.success(body.data.stationId)
                            } else {
                                Result.failure(Exception(body?.msg ?: "获取设备信息失败"))
                            }
                        } else {
                            Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                        }
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * 加载所有站点（并在外部统计每个站点的工单数量）
     */
    suspend fun loadStations(): Result<List<ChargingStationDto>> = withContext(Dispatchers.IO) {
        try {
            val resp = api.getChargingStations()
            if (resp.isSuccessful) {
                val body = resp.body()
                if (body?.code == 200 && body.data != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception(body?.msg ?: "加载站点失败"))
                }
            } else {
                Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 完成工单
     */
    suspend fun completeWorkOrder(workOrderId: Long, resolutionDetails: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val resp = api.completeWorkOrder(workOrderId, resolutionDetails)
                if (resp.isSuccessful) {
                    val body = resp.body()
                    if (body?.code == 200) {
                        Result.success(Unit)
                    } else {
                        Result.failure(Exception(body?.msg ?: "完成工单失败"))
                    }
                } else {
                    Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * 更新维修人员密码
     */
    suspend fun updatePassword(staffId: Long, newPassword: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val resp = api.updatePassword(staffId, newPassword)
                if (resp.isSuccessful) {
                    val body = resp.body()
                    if (body?.code == 200) {
                        Result.success(Unit)
                    } else {
                        Result.failure(Exception(body?.msg ?: "修改密码失败"))
                    }
                } else {
                    Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * 根据订单编号获取反馈列表
     */
    suspend fun getFeedbacksByOrderNo(orderNo: String): Result<List<FeedbackDto>> =
        withContext(Dispatchers.IO) {
            try {
                val resp = api.getFeedbacksByOrderNo(orderNo)
                if (resp.isSuccessful) {
                    val body = resp.body()
                    if (body?.code == 200 && body.data != null) {
                        Result.success(body.data)
                    } else {
                        Result.failure(Exception(body?.msg ?: "加载反馈失败"))
                    }
                } else {
                    Result.failure(Exception("网络请求失败: ${resp.code()} ${resp.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    // 如后端后续增加"更新工单状态"等接口，这里再补充对应方法
}
