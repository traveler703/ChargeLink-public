package com.example.chargelinkapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chargelinkapp.data.model.BatteryCabinetDetail
import com.example.chargelinkapp.data.model.BatteryDetail
import com.example.chargelinkapp.data.model.BatterySlot
import com.example.chargelinkapp.data.model.BatterySlotStatus
import com.example.chargelinkapp.data.model.ChargingPile
import com.example.chargelinkapp.data.repository.StationDetailRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 站点详情ViewModel
 */
@HiltViewModel
class StationDetailViewModel @Inject constructor(
    private val repository: StationDetailRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(StationDetailUiState())
    val uiState: StateFlow<StationDetailUiState> = _uiState.asStateFlow()
    
    fun loadStationDetail(stationId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val chargingPilesResult = repository.getChargingPiles(stationId)
            val batteryCabinetsResult = repository.getBatteryCabinets(stationId)
            
            chargingPilesResult.onSuccess { piles ->
                batteryCabinetsResult.onSuccess { cabinets ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        chargingPiles = piles,
                        batteryCabinets = cabinets,
                        error = null
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "加载电池仓位失败"
                    )
                }
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "加载充电桩失败"
                )
            }
        }
    }
    
    fun setActiveTab(tab: DetailTab) {
        _uiState.value = _uiState.value.copy(activeTab = tab)
    }
    
    fun setSelectedDevice(device: Any?) {
        _uiState.value = _uiState.value.copy(selectedDevice = device)
        
        // 如果选中的是电池槽位且状态为FULL或CHARGING，则获取电池详情
        if (device is BatterySlot) {
            when (device.status) {
                BatterySlotStatus.FULL, BatterySlotStatus.CHARGING -> {
                    getBatteryDetailsForSlot(device)
                }
                else -> {
                    // 清空电池详情
                    _uiState.value = _uiState.value.copy(selectedBatteryDetail = null)
                }
            }
        }
    }
    
    private fun getBatteryDetailsForSlot(slot: BatterySlot) {
        viewModelScope.launch {
            try {
                // 获取电池ID
                val batteryIdResult = repository.getBatteryIdBySlotId(slot.id.toLongOrNull() ?: -1L)
                batteryIdResult.onSuccess { batteryId ->
                    if (batteryId != -1L) {
                        // 获取电池详情
                        val batteryDetailResult = repository.getBatteryById(batteryId)
                        batteryDetailResult.onSuccess { batteryDetail ->
                            _uiState.value = _uiState.value.copy(
                                selectedBatteryDetail = batteryDetail,
                                batteryDetailError = null
                            )
                        }.onFailure { exception ->
                            _uiState.value = _uiState.value.copy(
                                selectedBatteryDetail = null,
                                batteryDetailError = "获取电池详情失败: ${exception.message}"
                            )
                        }
                    } else {
                        // 槽位中没有电池
                        _uiState.value = _uiState.value.copy(
                            selectedBatteryDetail = null,
                            batteryDetailError = "槽位中没有电池"
                        )
                    }
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        selectedBatteryDetail = null,
                        batteryDetailError = "获取电池ID失败: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    selectedBatteryDetail = null,
                    batteryDetailError = "获取电池信息失败: ${e.message}"
                )
            }
        }
    }
    
    fun toggleFavorite() {
        _uiState.value = _uiState.value.copy(
            isFavorite = !_uiState.value.isFavorite
        )
    }
}

/**
 * 站点详情UI状态
 */
data class StationDetailUiState(
    val isLoading: Boolean = false,
    val chargingPiles: List<ChargingPile> = emptyList(),
    val batteryCabinets: List<BatteryCabinetDetail> = emptyList(),
    val activeTab: DetailTab = DetailTab.CHARGING,
    val selectedDevice: Any? = null,
    val isFavorite: Boolean = false,
    val error: String? = null,
    val selectedBatteryDetail: BatteryDetail? = null,
    val batteryDetailError: String? = null
)

/**
 * 详情页标签
 */
enum class DetailTab {
    CHARGING, // 充电桩
    SWAP      // 换电柜
}

