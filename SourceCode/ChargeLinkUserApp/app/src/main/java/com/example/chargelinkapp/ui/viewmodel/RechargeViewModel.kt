package com.example.chargelinkapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chargelinkapp.data.api.RechargeOrderApiService
import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.RechargeOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RechargeViewModel @Inject constructor(
    private val rechargeOrderApiService: RechargeOrderApiService
) : ViewModel() {
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _currentOrder = MutableStateFlow<RechargeOrder?>(null)
    val currentOrder: StateFlow<RechargeOrder?> = _currentOrder.asStateFlow()
    
    private val _pendingPaymentOrder = MutableStateFlow<RechargeOrder?>(null)
    val pendingPaymentOrder: StateFlow<RechargeOrder?> = _pendingPaymentOrder.asStateFlow()
    
    private val _startRechargeState = MutableStateFlow<StartRechargeState>(StartRechargeState.Idle)
    val startRechargeState: StateFlow<StartRechargeState> = _startRechargeState.asStateFlow()
    
    /**
     * 开始充电
     */
    fun startRecharge(userId: Long, deviceCode: String) {
        viewModelScope.launch {
            _startRechargeState.value = StartRechargeState.Loading
            try {
                // 从设备编号中提取pileId（CP0000000013 -> 13）
                val pileId = extractPileId(deviceCode)
                if (pileId == null) {
                    _startRechargeState.value = StartRechargeState.Error("无效的设备编号格式")
                    _errorMessage.value = "无效的设备编号格式"
                    return@launch
                }
                
                val response = rechargeOrderApiService.startRecharge(userId, pileId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200) {
                        if (body.data == "充电订单开始成功") {
                            _startRechargeState.value = StartRechargeState.Success
                            // 获取最新的订单信息
                            loadUserOrders(userId)
                        } else {
                            val errorMsg = body.data ?: body.message ?: "开始充电失败"
                            _startRechargeState.value = StartRechargeState.Error(errorMsg)
                            _errorMessage.value = errorMsg
                        }
                    } else {
                        val errorMsg = body?.message ?: "未知错误"
                        _startRechargeState.value = StartRechargeState.Error(errorMsg)
                        _errorMessage.value = errorMsg
                    }
                } else {
                    val errorMsg = "网络请求失败: ${response.code()} ${response.message()}"
                    _startRechargeState.value = StartRechargeState.Error(errorMsg)
                    _errorMessage.value = errorMsg
                }
            } catch (e: Exception) {
                val errorMsg = "网络异常: ${e.message}"
                _startRechargeState.value = StartRechargeState.Error(errorMsg)
                _errorMessage.value = errorMsg
            }
        }
    }
    
    /**
     * 重置开始充电状态
     */
    fun resetStartRechargeState() {
        _startRechargeState.value = StartRechargeState.Idle
    }
    
    /**
     * 加载用户订单
     */
    fun loadUserOrders(userId: Long) {
        viewModelScope.launch {
            try {
                val response = rechargeOrderApiService.getOrdersByUserId(userId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200 && body.data != null) {
                        // 查找状态为charging的订单
                        val chargingOrder = body.data.find { 
                            it.orderStatus == com.example.chargelinkapp.data.model.OrderStatus.CHARGING 
                        }
                        _currentOrder.value = chargingOrder
                        
                        // 查找状态为pending_payment的订单
                        val pendingOrder = body.data.find { 
                            it.orderStatus == com.example.chargelinkapp.data.model.OrderStatus.PENDING_PAYMENT 
                        }
                        _pendingPaymentOrder.value = pendingOrder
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
    
    /**
     * 结束充电
     */
    fun endRecharge(orderId: Long, userId: Long) {
        viewModelScope.launch {
            try {
                val response = rechargeOrderApiService.endRecharge(orderId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200) {
                        if (body.data == "充电订单结束成功") {
                            // 清除当前充电订单
                            _currentOrder.value = null
                            // 重新加载订单以获取pending_payment状态的订单
                            loadUserOrders(userId)
                        } else {
                            _errorMessage.value = body.data ?: body.message
                        }
                    } else {
                        _errorMessage.value = body?.message ?: "未知错误"
                    }
                } else {
                    _errorMessage.value = "网络请求失败: ${response.code()} ${response.message()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络异常: ${e.message}"
            }
        }
    }
    
    /**
     * 支付订单
     */
    fun payOrder(userId: Long, orderId: Long) {
        viewModelScope.launch {
            try {
                val response = rechargeOrderApiService.payOrder(userId, orderId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200) {
                        val paymentResponse = body.data
                        if (paymentResponse != null && paymentResponse.payUrl.isNotBlank()) {
                            // 获取到支付URL，清除待支付订单
                            _pendingPaymentOrder.value = null
                        } else {
                            _errorMessage.value = body.message ?: "获取支付链接失败"
                        }
                    } else {
                        _errorMessage.value = body?.message ?: "未知错误"
                    }
                } else {
                    _errorMessage.value = "网络请求失败: ${response.code()} ${response.message()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络异常: ${e.message}"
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
        _currentOrder.value = null
    }
    
    /**
     * 清除待支付订单
     */
    fun clearPendingPaymentOrder() {
        _pendingPaymentOrder.value = null
    }
    
    /**
     * 从订单编号中提取实际的订单ID
     * 例如：C2025112900000034 -> 34
     * 格式：C + 日期(8位) + 订单ID(8位，可能前导0)
     */
    private fun extractOrderIdFromOrderNo(orderNo: String): Long? {
        return try {
            // 检查格式：以C开头，后面是日期和订单ID
            if (orderNo.startsWith("C") && orderNo.length >= 17) {
                // 提取最后8位作为订单ID（去掉前导0）
                val orderIdPart = orderNo.substring(9) // 跳过C和8位日期
                orderIdPart.toLongOrNull()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 根据订单ID和状态设置订单（用于从订单详情跳转）
     */
    fun setOrderByIdAndStatus(userId: Long, orderNo: String, orderStatus: String) {
        viewModelScope.launch {
            try {
                // 从订单编号中提取实际的订单ID
                val orderId = extractOrderIdFromOrderNo(orderNo)
                if (orderId == null) {
                    _errorMessage.value = "订单编号格式错误，无法提取订单ID"
                    return@launch
                }
                
                // 直接调用API获取订单详情
                val response = rechargeOrderApiService.getOrderById(orderId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.code == 200 && body.data != null) {
                        val targetOrder = body.data
                        // 检查订单状态是否匹配
                        val orderStatusMatches = when (orderStatus) {
                            "charging" -> targetOrder.orderStatus == com.example.chargelinkapp.data.model.OrderStatus.CHARGING
                            "pending_payment" -> targetOrder.orderStatus == com.example.chargelinkapp.data.model.OrderStatus.PENDING_PAYMENT
                            else -> false
                        }
                        
                        if (orderStatusMatches) {
                            when (orderStatus) {
                                "charging" -> {
                                    _currentOrder.value = targetOrder
                                }
                                "pending_payment" -> {
                                    _pendingPaymentOrder.value = targetOrder
                                }
                            }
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
    
    /**
     * 从设备编号中提取pileId
     * CP0000000013 -> 13
     */
    private fun extractPileId(deviceCode: String): Long? {
        return try {
            if (deviceCode.startsWith("CP")) {
                val numberPart = deviceCode.substring(2)
                numberPart.toLong()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * 开始充电状态
 */
sealed class StartRechargeState {
    object Idle : StartRechargeState()
    object Loading : StartRechargeState() // 正在开始充电
    object Success : StartRechargeState() // 开始充电成功
    data class Error(val message: String) : StartRechargeState() // 错误
}

