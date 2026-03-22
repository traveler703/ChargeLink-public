package com.example.chargelinkapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chargelinkapp.data.api.BatteryApiService
import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.BatterySlotInfo
import com.example.chargelinkapp.data.model.SlotStatus
import com.example.chargelinkapp.data.model.SwapOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BatterySwapViewModel @Inject constructor(
    private val batteryApiService: BatteryApiService
) : ViewModel() {
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _slots = MutableStateFlow<List<BatterySlotInfo>>(emptyList())
    val slots: StateFlow<List<BatterySlotInfo>> = _slots.asStateFlow()
    
    private val _currentSwapOrder = MutableStateFlow<SwapOrder?>(null)
    val currentSwapOrder: StateFlow<SwapOrder?> = _currentSwapOrder.asStateFlow()
    
    private val _selectedSlotId = MutableStateFlow<Long?>(null)
    val selectedSlotId: StateFlow<Long?> = _selectedSlotId.asStateFlow()
    
    private val _selectedSlotNumber = MutableStateFlow<Int?>(null)
    val selectedSlotNumber: StateFlow<Int?> = _selectedSlotNumber.asStateFlow()
    
    private val _isReturnOperation = MutableStateFlow<Boolean>(false)
    val isReturnOperation: StateFlow<Boolean> = _isReturnOperation.asStateFlow()
    
    private val _takeBatteryState = MutableStateFlow<TakeBatteryState>(TakeBatteryState.Idle)
    val takeBatteryState: StateFlow<TakeBatteryState> = _takeBatteryState.asStateFlow()
    
    /**
     * 加载换电柜的槽位信息
     */
    fun loadSlots(cabinetId: Long) {
        viewModelScope.launch {
            try {
                val response = batteryApiService.getSlotsByCabinetId(cabinetId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200 && body.data != null) {
                        _slots.value = body.data
                    } else {
                        _errorMessage.value = body?.message ?: "获取槽位信息失败"
                    }
                } else {
                    _errorMessage.value = "网络请求失败: ${response.code()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络异常: ${e.message}"
            }
        }
    }
    
    /**
     * 检查是否有可用的电池（用于确认对话框）
     */
    fun checkAvailableBatteries(cabinetId: Long) {
        viewModelScope.launch {
            _takeBatteryState.value = TakeBatteryState.Checking
            try {
                val response = batteryApiService.getSlotsByCabinetId(cabinetId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200 && body.data != null) {
                        _slots.value = body.data
                        
                        // 筛选有电池的槽位
                        val availableSlots = body.data.filter { 
                            it.slotStatus == SlotStatus.OCCUPIED 
                        }
                        
                        if (availableSlots.isEmpty()) {
                            _takeBatteryState.value = TakeBatteryState.NoBattery("没有可用的电池")
                        } else {
                            // 随机选择一个有电池的槽位
                            val selectedSlot = availableSlots.random()
                            _selectedSlotId.value = selectedSlot.slotId
                            _selectedSlotNumber.value = selectedSlot.slotNumber
                            _takeBatteryState.value = TakeBatteryState.Ready(selectedSlot)
                        }
                    } else {
                        _takeBatteryState.value = TakeBatteryState.Error(body?.message ?: "获取槽位信息失败")
                    }
                } else {
                    _takeBatteryState.value = TakeBatteryState.Error("网络请求失败: ${response.code()}")
                }
            } catch (e: Exception) {
                _takeBatteryState.value = TakeBatteryState.Error("网络异常: ${e.message}")
            }
        }
    }
    
    /**
     * 取出电池（确认后调用）
     */
    fun takeBattery(userId: Long, slotId: Long) {
        viewModelScope.launch {
            _takeBatteryState.value = TakeBatteryState.Taking
            try {
                // 标记这是取电池操作
                _isReturnOperation.value = false
                
                // 调用取出电池API
                val takeResponse = batteryApiService.takeBatteryFromSlot(userId, slotId)
                if (takeResponse.isSuccessful) {
                    val takeBody = takeResponse.body()
                    if (takeBody?.code == 200) {
                        if (takeBody.message == "电池取出成功，换电订单已创建" && takeBody.data != null) {
                            _currentSwapOrder.value = takeBody.data
                            _takeBatteryState.value = TakeBatteryState.Success
                        } else {
                            val errorMsg = takeBody.message ?: takeBody.data?.toString() ?: "未知错误"
                            _takeBatteryState.value = TakeBatteryState.Error(errorMsg)
                            _errorMessage.value = errorMsg
                        }
                    } else {
                        val errorMsg = takeBody?.message ?: "未知错误"
                        _takeBatteryState.value = TakeBatteryState.Error(errorMsg)
                        _errorMessage.value = errorMsg
                    }
                } else {
                    val errorMsg = "网络请求失败: ${takeResponse.code()} ${takeResponse.message()}"
                    _takeBatteryState.value = TakeBatteryState.Error(errorMsg)
                    _errorMessage.value = errorMsg
                }
            } catch (e: Exception) {
                val errorMsg = "网络异常: ${e.message}"
                _takeBatteryState.value = TakeBatteryState.Error(errorMsg)
                _errorMessage.value = errorMsg
            }
        }
    }
    
    /**
     * 重置取电池状态
     */
    fun resetTakeBatteryState() {
        _takeBatteryState.value = TakeBatteryState.Idle
    }
    
    /**
     * 归还电池
     */
    fun returnBattery(userId: Long, cabinetId: Long, batteryId: Long) {
        viewModelScope.launch {
            try {
                // 先加载槽位信息
                val response = batteryApiService.getSlotsByCabinetId(cabinetId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200 && body.data != null) {
                        _slots.value = body.data
                        
                        // 筛选空闲的槽位
                        val availableSlots = body.data.filter { 
                            it.slotStatus == SlotStatus.AVAILABLE 
                        }
                        
                        if (availableSlots.isEmpty()) {
                            _errorMessage.value = "没有可用的槽位"
                            return@launch
                        }
                        
                        // 随机选择一个空闲的槽位
                        val selectedSlot = availableSlots.random()
                        // 标记这是还电池操作
                        _isReturnOperation.value = true
                        _selectedSlotId.value = selectedSlot.slotId
                        _selectedSlotNumber.value = selectedSlot.slotNumber
                        
                        // 调用归还电池API
                        val returnResponse = batteryApiService.returnBatteryToSlot(userId, selectedSlot.slotId, batteryId)
                        if (returnResponse.isSuccessful) {
                            val returnBody = returnResponse.body()
                            if (returnBody?.code == 200) {
                                if (returnBody.message == "电池放回成功，换电订单已完成" && returnBody.data != null) {
                                    _currentSwapOrder.value = returnBody.data
                                } else {
                                    _errorMessage.value = returnBody.message ?: returnBody.data?.toString() ?: "未知错误"
                                }
                            } else {
                                _errorMessage.value = returnBody?.message ?: "未知错误"
                            }
                        } else {
                            _errorMessage.value = "网络请求失败: ${returnResponse.code()} ${returnResponse.message()}"
                        }
                    } else {
                        _errorMessage.value = body?.message ?: "获取槽位信息失败"
                    }
                } else {
                    _errorMessage.value = "网络请求失败: ${response.code()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络异常: ${e.message}"
            }
        }
    }
    
    /**
     * 获取用户当前使用的电池ID（从换电订单中获取）
     */
    fun getCurrentBatteryId(userId: Long, onResult: (Long?) -> Unit) {
        viewModelScope.launch {
            try {
                val response = batteryApiService.getSwapOrdersByUserId(userId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200 && body.data != null) {
                        // 查找状态为charging的订单
                        val chargingOrder = body.data.find { 
                            it.orderStatus == com.example.chargelinkapp.data.model.SwapOrderStatus.CHARGING 
                        }
                        onResult(chargingOrder?.batteryId)
                    } else {
                        onResult(null)
                    }
                } else {
                    onResult(null)
                }
            } catch (e: Exception) {
                onResult(null)
            }
        }
    }
    
    /**
     * 设置错误消息
     */
    fun setError(message: String) {
        _errorMessage.value = message
    }
    
    /**
     * 清除错误消息
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * 清除当前订单
     */
    fun clearCurrentOrder() {
        _currentSwapOrder.value = null
        _selectedSlotId.value = null
        _selectedSlotNumber.value = null
        _isReturnOperation.value = false
    }
    
    /**
     * 从设备编号中提取cabinetId
     * SC0000000003 -> 3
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
     * 从订单编号中提取实际的订单ID
     * 例如：S2025112900000021 -> 21
     * 格式：S + 日期(8位) + 订单ID(8位，可能前导0)
     */
    private fun extractOrderIdFromOrderNo(orderNo: String): Long? {
        return try {
            // 检查格式：以S开头，后面是日期和订单ID
            if (orderNo.startsWith("S") && orderNo.length >= 17) {
                // 提取最后8位作为订单ID（去掉前导0）
                val orderIdPart = orderNo.substring(9) // 跳过S和8位日期
                orderIdPart.toLongOrNull()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 根据订单编号和状态设置换电订单（用于从订单详情跳转）
     */
    fun setSwapOrderByIdAndStatus(orderNo: String, orderStatus: String) {
        viewModelScope.launch {
            try {
                // 从订单编号中提取实际的订单ID
                val orderId = extractOrderIdFromOrderNo(orderNo)
                if (orderId == null) {
                    _errorMessage.value = "订单编号格式错误，无法提取订单ID"
                    return@launch
                }
                
                // 清除之前的selectedSlotId，因为这是从订单详情进入，不是从操作进入
                _selectedSlotId.value = null
                
                // 直接调用API获取订单详情
                val response = batteryApiService.getSwapOrderById(orderId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200 && body.data != null) {
                        val targetOrder = body.data
                        // 检查订单状态是否匹配
                        val orderStatusMatches = when (orderStatus) {
                            "charging" -> targetOrder.orderStatus == com.example.chargelinkapp.data.model.SwapOrderStatus.CHARGING
                            else -> false
                        }
                        
                        if (orderStatusMatches) {
                            _currentSwapOrder.value = targetOrder
                        } else {
                            // 如果订单状态不匹配，设置错误消息
                            _errorMessage.value = "订单状态已改变，无法跳转"
                        }
                    } else {
                        _errorMessage.value = body?.message ?: "获取订单失败"
                    }
                } else {
                    _errorMessage.value = "网络请求失败: ${response.code()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络异常: ${e.message}"
            }
        }
    }
}

/**
 * 取电池状态
 */
sealed class TakeBatteryState {
    object Idle : TakeBatteryState()
    object Checking : TakeBatteryState() // 正在检查可用电池
    data class Ready(val slot: BatterySlotInfo) : TakeBatteryState() // 已准备好，可以确认
    data class NoBattery(val message: String) : TakeBatteryState() // 没有可用电池
    object Taking : TakeBatteryState() // 正在取出电池
    object Success : TakeBatteryState() // 取出成功
    data class Error(val message: String) : TakeBatteryState() // 错误
}

