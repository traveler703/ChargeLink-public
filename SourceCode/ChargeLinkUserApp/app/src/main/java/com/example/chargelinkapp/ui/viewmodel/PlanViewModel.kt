package com.example.chargelinkapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chargelinkapp.data.model.BatteryPlan
import com.example.chargelinkapp.data.model.ChargePlan
import com.example.chargelinkapp.data.model.PurchaseChargePlanResponse
import com.example.chargelinkapp.data.model.PurchaseBatteryPlanResponse
import com.example.chargelinkapp.data.repository.PlanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 套餐ViewModel
 * 管理套餐相关的UI状态和业务逻辑
 */
@HiltViewModel
class PlanViewModel @Inject constructor(
    private val planRepository: PlanRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PlanUiState())
    val uiState: StateFlow<PlanUiState> = _uiState.asStateFlow()
    
    /**
     * 加载推荐套餐
     * @param planType 套餐类型，可选值：null(全部)、"charge"(充电)、"battery"(换电)
     */
    fun loadRecommendedPlans(planType: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            planRepository.getRecommendedPlans(planType)
                .onSuccess { (chargePlans, batteryPlans) ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        chargePlans = chargePlans,
                        batteryPlans = batteryPlans,
                        error = null
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "加载套餐失败"
                    )
                }
        }
    }
    
    /**
     * 刷新套餐列表
     */
    fun refreshPlans(planType: String? = null) {
        loadRecommendedPlans(planType)
    }
    
    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * 购买充电套餐
     * @param userId 用户ID
     * @param chargePlanId 充电套餐ID
     * @return 购买响应，包含支付订单字符串
     */
    suspend fun purchaseChargePlan(userId: Long, chargePlanId: Long): PurchaseChargePlanResponse? {
        return planRepository.purchaseChargePlan(userId, chargePlanId).getOrNull()
    }
    
    /**
     * 购买换电套餐
     * @param userId 用户ID
     * @param batteryPlanId 换电套餐ID
     * @return 购买响应，包含支付订单字符串
     */
    suspend fun purchaseBatteryPlan(userId: Long, batteryPlanId: Long): PurchaseBatteryPlanResponse? {
        return planRepository.purchaseBatteryPlan(userId, batteryPlanId).getOrNull()
    }
    
    /**
     * 获取测试支付订单（0.01元）
     * 用于测试支付功能，直接返回0.01元的测试订单字符串
     * @return 测试订单响应，包含支付订单字符串
     */
    suspend fun getTestPaymentOrder(): com.example.chargelinkapp.data.model.TestPaymentOrderResponse? {
        return planRepository.getTestPaymentOrder().getOrNull()
    }
    
    /**
     * 获取测试支付URL（H5支付，可在浏览器打开）
     * 用于测试支付功能，返回可以在浏览器中打开的H5支付URL
     * @return 测试订单URL响应，包含支付URL
     */
    suspend fun getTestPaymentOrderUrl(): com.example.chargelinkapp.data.model.TestPaymentOrderUrlResponse? {
        return planRepository.getTestPaymentOrderUrl().getOrNull()
    }
}

/**
 * 套餐UI状态
 */
data class PlanUiState(
    val isLoading: Boolean = false,
    val chargePlans: List<ChargePlan> = emptyList(),
    val batteryPlans: List<BatteryPlan> = emptyList(),
    val error: String? = null
)

