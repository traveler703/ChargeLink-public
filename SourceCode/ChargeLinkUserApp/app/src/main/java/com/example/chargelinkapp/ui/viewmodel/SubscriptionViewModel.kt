package com.example.chargelinkapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chargelinkapp.data.local.UserSessionManager
import com.example.chargelinkapp.data.model.Subscription
import com.example.chargelinkapp.data.repository.PlanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 订阅ViewModel
 * 管理用户订阅相关的UI状态和业务逻辑
 */
@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val planRepository: PlanRepository,
    private val userSessionManager: UserSessionManager
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()
    
    /**
     * 加载用户活跃订阅
     */
    fun loadActiveSubscriptions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val userId = userSessionManager.getUserId()
            if (userId == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "用户未登录"
                )
                return@launch
            }
            
            planRepository.getActiveSubscriptions(userId)
                .onSuccess { subscriptions ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        subscriptions = subscriptions,
                        error = null
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "加载订阅失败"
                    )
                }
        }
    }
    
    /**
     * 刷新订阅列表
     */
    fun refreshSubscriptions() {
        loadActiveSubscriptions()
    }
    
    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

/**
 * 订阅UI状态
 */
data class SubscriptionUiState(
    val isLoading: Boolean = false,
    val subscriptions: List<Subscription> = emptyList(),
    val error: String? = null
)

