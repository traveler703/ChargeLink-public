package com.example.chargelinkapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chargelinkapp.data.model.Order
import com.example.chargelinkapp.data.model.OrderSummary
import com.example.chargelinkapp.data.repository.OrderRepository
import com.example.chargelinkapp.data.api.RechargeOrderApiService
import com.example.chargelinkapp.data.api.BatteryApiService
import com.example.chargelinkapp.data.api.StationDetailApiService
import com.example.chargelinkapp.data.model.BatterySlotInfo
import com.example.chargelinkapp.data.model.SlotStatus
import com.example.chargelinkapp.data.model.BatterySwapCabinetNetworkModel
import com.example.chargelinkapp.data.model.StationNetworkModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 订单ViewModel
 * 管理订单相关的UI状态和业务逻辑
 */
@HiltViewModel
class OrderViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val rechargeOrderApiService: RechargeOrderApiService,
    private val batteryApiService: BatteryApiService,
    private val stationDetailApiService: StationDetailApiService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()
    
    private val _endOrderState = MutableStateFlow<EndOrderState>(EndOrderState.Idle)
    val endOrderState: StateFlow<EndOrderState> = _endOrderState.asStateFlow()
    
    /**
     * 加载订单列表（使用轻量级接口，提升性能）
     * @param userId 用户ID（必需）
     * @param orderStatus 订单状态筛选，可选值：charging(进行中)、pending_payment(等待支付)、completed(已完成)，不传或传空表示全部
     * @param serviceType 服务类型筛选，可选值：swap(换电)、recharge(充电)，不传或传空表示全部
     */
    fun loadOrders(
        userId: Long,
        orderStatus: String? = null,
        serviceType: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // 使用轻量级接口获取订单列表摘要
            orderRepository.getOrderListSummary(userId, orderStatus, serviceType)
                .collect { result ->
                    if (result.isSuccess) {
                        // 将 OrderSummary 转换为 Order（用于UI显示）
                        val orderSummaries = result.getOrNull() ?: emptyList()
                        val orders = orderSummaries.map { it.toOrder() }
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            orders = orders,
                            error = null
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.exceptionOrNull()?.message ?: "加载订单失败"
                        )
                    }
                }
        }
    }

    /**
     * 加载订单详情
     * @param orderId 订单ID（格式化的订单ID，如 C2025112400000028）
     */
    fun loadOrderDetail(orderId: String) {
        viewModelScope.launch {
            orderRepository.getOrderDetail(orderId)
                .collect { result ->
                    if (result.isSuccess) {
                        val order = result.getOrNull()
                        // 可以在这里处理订单详情，比如更新UI状态
                        // 目前先不做处理，详情页可以直接调用
                    }
                }
        }
    }
    
    /**
     * 刷新订单列表
     */
    fun refreshOrders(userId: Long, orderStatus: String? = null, serviceType: String? = null) {
        loadOrders(userId, orderStatus, serviceType)
    }
    
    /**
     * 结束充电订单
     * @param orderId 订单ID（rawOrderId，用于API调用）
     */
    fun endOrder(orderId: Long) {
        viewModelScope.launch {
            _endOrderState.value = EndOrderState.Loading
            try {
                val response = rechargeOrderApiService.endRecharge(orderId)
                if (response.isSuccessful && response.body()?.code == 200) {
                    _endOrderState.value = EndOrderState.Success
                } else {
                    _endOrderState.value = EndOrderState.Error(
                        response.body()?.message ?: "结束订单失败"
                    )
                }
            } catch (e: Exception) {
                _endOrderState.value = EndOrderState.Error(
                    e.message ?: "结束订单失败：网络错误"
                )
            }
        }
    }
    
    /**
     * 重置结束订单状态
     */
    fun resetEndOrderState() {
        _endOrderState.value = EndOrderState.Idle
    }
    
    private val _payOrderState = MutableStateFlow<PayOrderState>(PayOrderState.Idle)
    val payOrderState: StateFlow<PayOrderState> = _payOrderState.asStateFlow()
    
    /**
     * 支付订单
     * @param userId 用户ID
     * @param orderId 订单ID（rawOrderId，用于API调用）
     */
    fun payOrder(userId: Long, orderId: Long) {
        viewModelScope.launch {
            _payOrderState.value = PayOrderState.Loading
            try {
                val response = rechargeOrderApiService.payOrder(userId, orderId)
                if (response.isSuccessful && response.body()?.code == 200) {
                    val paymentResponse = response.body()?.data
                    if (paymentResponse != null && paymentResponse.payUrl.isNotBlank()) {
                        _payOrderState.value = PayOrderState.Success(paymentResponse.payUrl)
                    } else {
                        _payOrderState.value = PayOrderState.Error("获取支付链接失败")
                    }
                } else {
                    _payOrderState.value = PayOrderState.Error(
                        response.body()?.message ?: "支付失败"
                    )
                }
            } catch (e: Exception) {
                _payOrderState.value = PayOrderState.Error(
                    e.message ?: "支付失败：网络错误"
                )
            }
        }
    }
    
    /**
     * 重置支付订单状态
     */
    fun resetPayOrderState() {
        _payOrderState.value = PayOrderState.Idle
    }
    
    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    // 归还电池相关状态
    private val _returnBatteryState = MutableStateFlow<ReturnBatteryState>(ReturnBatteryState.Idle)
    val returnBatteryState: StateFlow<ReturnBatteryState> = _returnBatteryState.asStateFlow()
    
    private val _availableSlots = MutableStateFlow<List<BatterySlotInfo>>(emptyList())
    val availableSlots: StateFlow<List<BatterySlotInfo>> = _availableSlots.asStateFlow()
    
    private val _cabinetInfo = MutableStateFlow<BatterySwapCabinetNetworkModel?>(null)
    val cabinetInfo: StateFlow<BatterySwapCabinetNetworkModel?> = _cabinetInfo.asStateFlow()
    
    private val _stationInfo = MutableStateFlow<StationNetworkModel?>(null)
    val stationInfo: StateFlow<StationNetworkModel?> = _stationInfo.asStateFlow()
    
    /**
     * 从二维码中提取换电柜ID
     */
    fun extractCabinetId(deviceCode: String): Long? {
        return try {
            if (deviceCode.startsWith("SC")) {
                val numberPart = deviceCode.substring(2)
                numberPart.toLong()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 扫描换电柜二维码后，获取槽位信息并检查是否有空闲槽位
     */
    fun checkCabinetSlots(cabinetId: Long) {
        viewModelScope.launch {
            _returnBatteryState.value = ReturnBatteryState.LoadingSlots
            try {
                // 先获取换电柜信息
                val cabinetResponse = batteryApiService.getBatterySwapCabinetById(cabinetId)
                if (cabinetResponse.isSuccessful && cabinetResponse.body()?.code == 200) {
                    val cabinet = cabinetResponse.body()?.data
                    _cabinetInfo.value = cabinet
                    
                    // 根据换电柜的stationId获取站点信息
                    cabinet?.stationId?.let { stationId ->
                        try {
                            val stationResponse = stationDetailApiService.getChargingStationById(stationId)
                            if (stationResponse.isSuccessful && stationResponse.body()?.code == 200) {
                                _stationInfo.value = stationResponse.body()?.data
                            }
                        } catch (e: Exception) {
                            // 获取站点信息失败不影响主流程，只记录日志
                            Log.w("OrderViewModel", "获取站点信息失败: ${e.message}")
                        }
                    }
                }
                
                // 获取槽位信息
                val response = batteryApiService.getSlotsByCabinetId(cabinetId)
                if (response.isSuccessful && response.body()?.code == 200) {
                    val slots = response.body()?.data ?: emptyList()
                    val available = slots.filter { it.slotStatus == SlotStatus.AVAILABLE }
                    _availableSlots.value = available
                    
                    if (available.isEmpty()) {
                        _returnBatteryState.value = ReturnBatteryState.NoAvailableSlot("该换电柜没有空闲槽位")
                    } else {
                        _returnBatteryState.value = ReturnBatteryState.SlotsReady(available)
                    }
                } else {
                    _returnBatteryState.value = ReturnBatteryState.Error(
                        response.body()?.message ?: "获取槽位信息失败"
                    )
                }
            } catch (e: Exception) {
                _returnBatteryState.value = ReturnBatteryState.Error(
                    e.message ?: "获取槽位信息失败：网络错误"
                )
            }
        }
    }
    
    /**
     * 归还电池到指定槽位
     */
    fun returnBatteryToSlot(userId: Long, slotId: Long, batteryId: Long) {
        viewModelScope.launch {
            _returnBatteryState.value = ReturnBatteryState.Returning
            try {
                val response = batteryApiService.returnBatteryToSlot(userId, slotId, batteryId)
                if (response.isSuccessful && response.body()?.code == 200) {
                    _returnBatteryState.value = ReturnBatteryState.Success
                } else {
                    _returnBatteryState.value = ReturnBatteryState.Error(
                        response.body()?.message ?: "归还电池失败"
                    )
                }
            } catch (e: Exception) {
                _returnBatteryState.value = ReturnBatteryState.Error(
                    e.message ?: "归还电池失败：网络错误"
                )
            }
        }
    }
    
    /**
     * 重置归还电池状态
     */
    fun resetReturnBatteryState() {
        _returnBatteryState.value = ReturnBatteryState.Idle
        _availableSlots.value = emptyList()
        _cabinetInfo.value = null
        _stationInfo.value = null
    }
}

/**
 * 归还电池状态
 */
sealed class ReturnBatteryState {
    object Idle : ReturnBatteryState()
    object LoadingSlots : ReturnBatteryState() // 正在加载槽位信息
    data class SlotsReady(val slots: List<BatterySlotInfo>) : ReturnBatteryState() // 槽位已准备好
    data class NoAvailableSlot(val message: String) : ReturnBatteryState() // 没有空闲槽位
    object Returning : ReturnBatteryState() // 正在归还
    object Success : ReturnBatteryState() // 归还成功
    data class Error(val message: String) : ReturnBatteryState() // 错误
}

/**
 * 订单UI状态
 */
data class OrderUiState(
    val isLoading: Boolean = false,
    val orders: List<Order> = emptyList(),
    val error: String? = null
)

/**
 * 订单提交状态
 */
data class OrderSubmitState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

/**
 * 结束订单状态
 */
sealed class EndOrderState {
    object Idle : EndOrderState()
    object Loading : EndOrderState()
    object Success : EndOrderState()
    data class Error(val message: String) : EndOrderState()
}

/**
 * 支付订单状态
 */
sealed class PayOrderState {
    object Idle : PayOrderState()
    object Loading : PayOrderState()
    data class Success(val payUrl: String) : PayOrderState()
    data class Error(val message: String) : PayOrderState()
}

/**
 * 将 OrderSummary 转换为 Order（用于UI显示）
 * 轻量级数据转换为完整数据模型
 */
private fun OrderSummary.toOrder(): Order {
    return Order(
        orderId = this.orderId,
        rawOrderId = null, // 轻量级接口不返回 rawOrderId
        serviceType = this.serviceType,
        serviceTypeName = this.serviceTypeName,
        orderStatus = this.orderStatus,
        orderStatusName = this.orderStatusName,
        locationName = this.locationName,
        locationAddress = this.locationAddress,
        startTime = this.startTime,
        endTime = this.endTime,
        amount = this.amount,
        paymentId = if (this.paid) 1L else null, // 根据 paid 字段推断
        pileId = null, // 轻量级接口不返回
        batteryId = null, // 轻量级接口不返回
        powerUsed = null, // 轻量级接口不返回
        policyId = null, // 轻量级接口不返回
        priceStrategy = null, // 轻量级接口不返回（这是最重的数据）
        paymentFinishTime = null, // 轻量级接口不返回
        paymentMethod = null // 轻量级接口不返回
    )
}

