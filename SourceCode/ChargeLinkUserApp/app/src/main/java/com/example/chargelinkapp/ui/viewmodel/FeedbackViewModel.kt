package com.example.chargelinkapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chargelinkapp.data.local.UserSession
import com.example.chargelinkapp.data.local.UserSessionManager
import com.example.chargelinkapp.data.model.Feedback
import com.example.chargelinkapp.data.model.Order
import com.example.chargelinkapp.data.repository.FeedbackRepository
import com.example.chargelinkapp.data.repository.OrderRepository
import com.example.chargelinkapp.domain.workorder.StationDeviceResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 反馈ViewModel
 * 处理反馈相关的业务逻辑
 */
@HiltViewModel
class FeedbackViewModel @Inject constructor(
    private val feedbackRepository: FeedbackRepository,
    private val orderRepository: OrderRepository,
    private val userSessionManager: UserSessionManager,
    private val stationDeviceResolver: StationDeviceResolver
) : ViewModel() {
    
    private val _submitState = MutableStateFlow<SubmitState>(SubmitState.Idle)
    val submitState: StateFlow<SubmitState> = _submitState.asStateFlow()
    
    private val _feedbacksState = MutableStateFlow<FeedbacksState>(FeedbacksState.Idle)
    val feedbacksState: StateFlow<FeedbacksState> = _feedbacksState.asStateFlow()
    
    private val _feedbacks = MutableStateFlow<List<Feedback>>(emptyList())
    val feedbacks: StateFlow<List<Feedback>> = _feedbacks.asStateFlow()

    private val _visitedSites = MutableStateFlow<List<VisitedSite>>(emptyList())
    val visitedSites: StateFlow<List<VisitedSite>> = _visitedSites.asStateFlow()

    private val _visitedSitesLoading = MutableStateFlow(false)
    val visitedSitesLoading: StateFlow<Boolean> = _visitedSitesLoading.asStateFlow()

    private val _visitedSitesError = MutableStateFlow<String?>(null)
    val visitedSitesError: StateFlow<String?> = _visitedSitesError.asStateFlow()

    private var visitedSitesOwnerId: Long? = null
    
    // 用户站点列表（用于故障上报表单）
    private val _userStations = MutableStateFlow<List<String>>(emptyList())
    val userStations: StateFlow<List<String>> = _userStations.asStateFlow()
    
    private val _stationsLoading = MutableStateFlow(false)
    val stationsLoading: StateFlow<Boolean> = _stationsLoading.asStateFlow()
    
    // 订单反馈状态映射（orderKey -> hasFeedback）
    private val _orderFeedbackStatus = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val orderFeedbackStatus: StateFlow<Map<String, Boolean>> = _orderFeedbackStatus.asStateFlow()
    
    val userSession: StateFlow<UserSession?> = userSessionManager.userSessionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )
    
    /**
     * 上传反馈图片
     * @param imageFile 图片文件
     * @return 上传成功后的图片URL
     */
    suspend fun uploadFeedbackImage(imageFile: java.io.File): Result<String> {
        return feedbackRepository.uploadFeedbackImage(imageFile)
    }
    
    /**
     * 提交用户反馈
     * @param userId 用户ID
     * @param feedbackType 反馈类型
     * @param title 反馈标题
     * @param description 反馈描述
     * @param contactInfo 联系方式（可选）
     * @param imageUrls 图片URL列表（可选，逗号分隔的URL字符串）
     * @param stationHint 站点/地址提示信息，用于后续解析设备（可选）
     */
    fun submitFeedback(
        userId: Long,
        feedbackType: String,
        title: String,
        description: String,
        contactInfo: String? = null,
        imageUrls: String? = null,
        stationHint: String? = null,
        orderNo: String? = null
    ) {
        viewModelScope.launch {
            _submitState.value = SubmitState.Loading
            
            runCatching { stationDeviceResolver.resolve(stationHint) }
                .onFailure { Log.w("FeedbackViewModel", "站点/设备解析失败（预留接口）", it) }
            
            feedbackRepository.submitFeedback(
                userId,
                feedbackType,
                title,
                description,
                contactInfo,
                imageUrls,
                orderNo
            )
                .collect { result ->
                    _submitState.value = when {
                        result.isSuccess -> SubmitState.Success
                        result.isFailure -> SubmitState.Error(result.exceptionOrNull()?.message ?: "提交失败")
                        else -> SubmitState.Error("提交失败")
                    }
                }
        }
    }
    
    /**
     * 获取用户的反馈列表
     * @param userId 用户ID
     */
    fun getUserFeedbacks(userId: Long) {
        viewModelScope.launch {
            _feedbacksState.value = FeedbacksState.Loading
            
            feedbackRepository.getUserFeedbacks(userId)
                .collect { result ->
                    _feedbacksState.value = when {
                        result.isSuccess -> {
                            _feedbacks.value = result.getOrDefault(emptyList())
                            FeedbacksState.Success
                        }
                        result.isFailure -> FeedbacksState.Error(result.exceptionOrNull()?.message ?: "获取反馈列表失败")
                        else -> FeedbacksState.Error("获取反馈列表失败")
                    }
                }
        }
    }

    fun loadVisitedSites(userId: Long, force: Boolean = false) {
        if (!force && visitedSitesOwnerId == userId && _visitedSites.value.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            _visitedSitesLoading.value = true
            _visitedSitesError.value = null
            orderRepository.getOrders(userId)
                .collect { result ->
                    if (result.isSuccess) {
                        val orders = result.getOrDefault(emptyList())
                        visitedSitesOwnerId = userId
                        _visitedSites.value = buildVisitedSites(orders)
                    } else {
                        _visitedSitesError.value = result.exceptionOrNull()?.message ?: "获取可上报站点失败"
                        _visitedSites.value = emptyList()
                    }
                    _visitedSitesLoading.value = false
                }
        }
    }
    
    /**
     * 重置提交状态
     */
    fun resetSubmitState() {
        _submitState.value = SubmitState.Idle
    }
    
    /**
     * 重置反馈列表状态
     */
    fun resetFeedbacksState() {
        _feedbacksState.value = FeedbacksState.Idle
    }
    
    /**
     * 获取用户站点列表（从历史订单中提取）
     * @param userId 用户ID
     */
    fun getUserStations(userId: Long) {
        viewModelScope.launch {
            _stationsLoading.value = true
            orderRepository.getOrders(userId)
                .collect { result ->
                    if (result.isSuccess) {
                        val orders = result.getOrDefault(emptyList())
                        // 从订单中提取唯一的站点名称
                        val stations = orders
                            .mapNotNull { it.locationName }
                            .distinct()
                            .sorted()
                        _userStations.value = stations
                    } else {
                        _userStations.value = emptyList()
                    }
                    _stationsLoading.value = false
                }
        }
    }
    
    /**
     * 检查订单是否已有反馈
     * @param orderNo 订单编号
     * @param orderKey 订单唯一标识（用于状态映射）
     */
    fun checkOrderFeedbackByOrderNo(orderNo: String, orderKey: String) {
        viewModelScope.launch {
            // 直接通过订单号查询反馈，更准确
            feedbackRepository.getFeedbacksByOrderNo(orderNo)
                .collect { result ->
                    val hasFeedback = result.isSuccess && result.getOrDefault(emptyList()).isNotEmpty()
                    _orderFeedbackStatus.value = _orderFeedbackStatus.value.toMutableMap().apply {
                        put(orderKey, hasFeedback)
                    }
                }
        }
    }
    

    private fun buildVisitedSites(orders: List<Order>): List<VisitedSite> {
        if (orders.isEmpty()) return emptyList()
        val grouped = orders.groupBy {
            "${it.locationName}|${it.locationAddress}|${it.serviceType}"
        }

        val sites = mutableListOf<VisitedSite>()
        grouped.forEach { (key, groupOrders) ->
            val siteOrders = groupOrders.mapNotNull { order ->
                val rawOrderId = order.rawOrderId ?: return@mapNotNull null
                VisitedSiteOrder(
                    rawOrderId = rawOrderId,
                    displayOrderId = order.orderId,
                    serviceType = order.serviceType,
                    startTime = order.startTime,
                    endTime = order.endTime
                )
            }.sortedByDescending { it.startTime ?: "" }

            if (siteOrders.isNotEmpty()) {
                val representative = groupOrders.first()
                sites += VisitedSite(
                    key = key,
                    name = representative.locationName.ifBlank { "历史站点" },
                    address = representative.locationAddress,
                    serviceType = representative.serviceType,
                    orders = siteOrders
                )
            }
        }

        return sites.sortedByDescending { it.orders.firstOrNull()?.startTime ?: "" }
    }
}

/**
 * 提交状态密封类
 */
sealed class SubmitState {
    object Idle : SubmitState()
    object Loading : SubmitState()
    object Success : SubmitState()
    data class Error(val message: String) : SubmitState()
}

/**
 * 反馈列表状态密封类
 */
sealed class FeedbacksState {
    object Idle : FeedbacksState()
    object Loading : FeedbacksState()
    object Success : FeedbacksState()
    data class Error(val message: String) : FeedbacksState()
}

data class VisitedSite(
    val key: String,
    val name: String,
    val address: String?,
    val serviceType: String,
    val orders: List<VisitedSiteOrder>
)

data class VisitedSiteOrder(
    val rawOrderId: Long,
    val displayOrderId: String,
    val serviceType: String,
    val startTime: String?,
    val endTime: String?
)