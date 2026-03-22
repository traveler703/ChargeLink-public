package com.chargelink.worker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chargelink.worker.data.api.toStation
import com.chargelink.worker.data.api.toUserProfile
import com.chargelink.worker.data.models.MaintenanceRecord
import com.chargelink.worker.data.models.Station
import com.chargelink.worker.data.models.UserProfile
import com.chargelink.worker.data.models.WorkOrder
import com.chargelink.worker.data.models.WorkOrderStatus
import com.chargelink.worker.data.repository.WorkerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: WorkerRepository
) : ViewModel() {

    private val _stations = MutableStateFlow<List<Station>>(emptyList())
    val stations: StateFlow<List<Station>> = _stations.asStateFlow()

    private val _workOrders = MutableStateFlow<List<WorkOrder>>(emptyList())
    val workOrders: StateFlow<List<WorkOrder>> = _workOrders.asStateFlow()

    private val _userProfile = MutableStateFlow(
        UserProfile(
            id = "",
            name = "——",
            phone = "",
            email = "",
            employeeId = "",
            joinDate = ""
        )
    )
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _maintenanceRecords =
        MutableStateFlow<List<MaintenanceRecord>>(emptyList())
    val maintenanceRecords: StateFlow<List<MaintenanceRecord>> = _maintenanceRecords.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess.asStateFlow()

    private val _staffId = MutableStateFlow<Long?>(null)
    val staffId: StateFlow<Long?> = _staffId.asStateFlow()

    /**
     * 登录：先调用后端登录接口，成功后再按手机号加载资料/工单/站点
     */
    fun login(phone: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _loginSuccess.value = false

            repository.login(phone, password)
                .onSuccess {
                    onLoginSuccess(phone)
                    _loginSuccess.value = true
                    _isLoading.value = false
                }
                .onFailure { throwable ->
                    _error.value = "手机号或密码错误"
                    _isLoading.value = false
                }
        }
    }

    /**
     * 登录成功后调用，按手机号加载当前运维人员、该人员工单和相关站点
     */
    fun onLoginSuccess(phone: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            // 1. 加载当前运维人员信息
            val staffResult = repository.loadProfileByPhone(phone)
            staffResult
                .onSuccess { dto ->
                    _staffId.value = dto.staffId
                    _userProfile.value = dto.toUserProfile()
                }
                .onFailure { _error.value = "加载用户信息失败" }

            // 2. 先加载站点（初始化站点列表）
            repository.loadStations()
                .onSuccess { stationDtos ->
                    _stations.value = stationDtos.map { dto ->
                        dto.toStation(workOrderCount = 0) // 先初始化为0，后续会更新
                    }
                }
                .onFailure { _error.value = "加载站点信息失败" }

            // 3. 加载该运维人员负责的工单
            _staffId.value?.let { id ->
                repository.loadWorkOrdersForStaff(id)
                    .onSuccess { orders ->
                        _workOrders.value = orders
                        // 异步补充缺失的站点编号，完成后会自动更新站点工单数量统计
                        supplementWorkOrderStationInfo(orders)
                        // 立即进行一次统计（使用当前已有的stationId）
                        updateStationWorkOrderCounts()
                    }
                    .onFailure { _error.value = "加载工单信息失败" }
            }

            _isLoading.value = false
        }
    }

    fun updateWorkOrderStatus(workOrderId: String, status: WorkOrderStatus, partsRequest: String?) {
        // 当前后端还没有对应的"更新工单状态"接口，这里暂时只更新本地状态
        _workOrders.value = _workOrders.value.map { order ->
            if (order.id == workOrderId) {
                order.copy(status = status, partsRequest = partsRequest)
            } else {
                order
            }
        }

        // 更新站点工单数量统计
        updateStationWorkOrderCounts()
    }

    /**
     * 完成工单（调用API）
     */
    fun completeWorkOrder(workOrderId: String, resolutionDetails: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val workOrderIdLong = workOrderId.toLongOrNull()
            if (workOrderIdLong == null) {
                _error.value = "无效的工单ID"
                _isLoading.value = false
                return@launch
            }

            repository.completeWorkOrder(workOrderIdLong, resolutionDetails)
                .onSuccess {
                    // 刷新工单列表以获取最新的lastUpdated字段
                    _staffId.value?.let { id ->
                        repository.loadWorkOrdersForStaff(id)
                            .onSuccess { orders ->
                                _workOrders.value = orders
                                // 异步补充缺失的站点编号
                                supplementWorkOrderStationInfo(orders)
                                // 更新站点工单数量统计
                                updateStationWorkOrderCounts()
                            }
                            .onFailure { 
                                // 即使刷新失败，也更新本地状态
                                _workOrders.value = _workOrders.value.map { order ->
                                    if (order.id == workOrderId) {
                                        order.copy(
                                            status = WorkOrderStatus.SUCCESS,
                                            partsRequest = resolutionDetails
                                        )
                                    } else {
                                        order
                                    }
                                }
                                updateStationWorkOrderCounts()
                            }
                    }
                    _isLoading.value = false
                }
                .onFailure { throwable ->
                    _error.value = throwable.message ?: "完成工单失败"
                    _isLoading.value = false
                }
        }
    }

    /**
     * 修改密码
     */
    fun updatePassword(newPassword: String) {
        viewModelScope.launch {
            _staffId.value?.let { staffId ->
                _isLoading.value = true
                _error.value = null

                repository.updatePassword(staffId, newPassword)
                    .onSuccess {
                        _isLoading.value = false
                    }
                    .onFailure { throwable ->
                        _error.value = throwable.message ?: "修改密码失败"
                        _isLoading.value = false
                    }
            } ?: run {
                _error.value = "未登录，无法修改密码"
            }
        }
    }

    /**
     * 更新站点工单数量统计（仅统计未处理的工单）
     */
    private fun updateStationWorkOrderCounts() {
        _stations.value = _stations.value.map { station ->
            val pendingCount = _workOrders.value.filter { workOrder ->
                workOrder.staffId == _staffId.value &&
                workOrder.status == WorkOrderStatus.PENDING &&
                workOrder.stationId == station.id
            }.size
            station.copy(workOrderCount = pendingCount)
        }
    }

    fun updateProfile(profile: UserProfile) {
        // 目前后端暂未定义资料编辑接口，先只本地更新，后续可扩展调用 API
        viewModelScope.launch {
            _userProfile.value = profile
        }
    }

    fun clearLoginSuccess() {
        _loginSuccess.value = false
        _error.value = null
    }

    /**
     * 退出登录：清除所有用户数据
     */
    fun logout() {
        viewModelScope.launch {
            // 清除所有用户相关数据
            _stations.value = emptyList()
            _workOrders.value = emptyList()
            _maintenanceRecords.value = emptyList()
            _userProfile.value = UserProfile(
                id = "",
                name = "——",
                phone = "",
                email = "",
                employeeId = "",
                joinDate = ""
            )
            _staffId.value = null
            _loginSuccess.value = false
            _error.value = null
            _isLoading.value = false
        }
    }

    /**
     * 刷新工单数据
     */
    fun refreshWorkOrders() {
        viewModelScope.launch {
            _staffId.value?.let { id ->
                _isLoading.value = true
                _error.value = null

                repository.loadWorkOrdersForStaff(id)
                    .onSuccess { orders ->
                        _workOrders.value = orders
                        // 立即进行一次统计（使用当前已有的stationId）
                        updateStationWorkOrderCounts()
                        // 异步补充缺失的站点编号，完成后会自动更新站点工单数量统计
                        supplementWorkOrderStationInfo(orders)

                        _isLoading.value = false
                    }
                    .onFailure { throwable ->
                        _error.value = "刷新工单信息失败"
                        _isLoading.value = false
                    }
            }
        }
    }

    /**
     * 获取站点详细信息
     * 如果stationId为null，则通过设备ID查找站点
     */
    suspend fun getFeedbacksByOrderNo(orderNo: String): Result<List<com.chargelink.worker.data.api.FeedbackDto>> {
        return repository.getFeedbacksByOrderNo(orderNo)
    }

    suspend fun getStationInfo(
        stationId: String?,
        deviceId: String?,
        deviceType: com.chargelink.worker.data.models.DeviceType
    ): Result<com.chargelink.worker.data.api.ChargingStationDto> {
        return if (stationId != null && stationId != "0") {
            // 直接通过stationId获取
            repository.getStationById(stationId.toLongOrNull() ?: 0L)
        } else if (deviceId != null) {
            // 通过设备ID查找站点
            val deviceIdLong = deviceId.toLongOrNull() ?: return Result.failure(Exception("无效的设备ID"))
            val deviceTypeString = when (deviceType) {
                com.chargelink.worker.data.models.DeviceType.CHARGER -> "charger"
                com.chargelink.worker.data.models.DeviceType.CABINET -> "cabinet"
                com.chargelink.worker.data.models.DeviceType.BATTERY -> "battery"
            }
            repository.findStationIdByDevice(deviceIdLong, deviceTypeString)
                .fold(
                    onSuccess = { foundStationId ->
                        repository.getStationById(foundStationId)
                    },
                    onFailure = { Result.failure(it) }
                )
        } else {
            Result.failure(Exception("无法获取站点信息：缺少stationId和deviceId"))
        }
    }

    /**
     * 补充工单的站点信息（对于stationId为"0"的工单，通过设备ID查找站点）
     */
    private fun supplementWorkOrderStationInfo(orders: List<WorkOrder>) {
        viewModelScope.launch {
            // 找出需要补充站点信息的工单
            val ordersToSupplement = orders.filter { 
                (it.stationId == "0" || it.stationId.isEmpty()) && 
                it.deviceNumber != "未知设备" 
            }

            if (ordersToSupplement.isEmpty()) return@launch

            // 并发查找所有缺失的站点信息
            val updatedOrders = ordersToSupplement.map { order ->
                async {
                    val deviceIdLong = order.deviceNumber.toLongOrNull()
                    if (deviceIdLong != null) {
                        val deviceTypeString = when (order.deviceType) {
                            com.chargelink.worker.data.models.DeviceType.CHARGER -> "charger"
                            com.chargelink.worker.data.models.DeviceType.CABINET -> "cabinet"
                            com.chargelink.worker.data.models.DeviceType.BATTERY -> "battery"
                        }
                        repository.findStationIdByDevice(deviceIdLong, deviceTypeString)
                            .fold(
                                onSuccess = { stationId ->
                                    repository.getStationById(stationId).fold(
                                        onSuccess = { stationDto ->
                                            order.copy(
                                                stationId = stationId.toString(),
                                                stationName = stationDto.stationName
                                            )
                                        },
                                        onFailure = { order }
                                    )
                                },
                                onFailure = { order }
                            )
                    } else {
                        order
                    }
                }
            }.awaitAll()

            // 更新工单列表
            val currentOrders = _workOrders.value.toMutableList()
            updatedOrders.forEach { updatedOrder ->
                val index = currentOrders.indexOfFirst { it.id == updatedOrder.id }
                if (index >= 0) {
                    currentOrders[index] = updatedOrder
                }
            }
            _workOrders.value = currentOrders
            
            // 更新站点工单数量统计（在站点信息补充完成后）
            updateStationWorkOrderCounts()
        }
    }
}

