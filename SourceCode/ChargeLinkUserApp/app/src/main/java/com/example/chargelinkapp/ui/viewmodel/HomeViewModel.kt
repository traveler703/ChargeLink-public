package com.example.chargelinkapp.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amap.api.location.AMapLocationClient
import com.amap.api.services.core.LatLonPoint
import com.amap.api.services.geocoder.GeocodeResult
import com.amap.api.services.geocoder.GeocodeSearch
import com.amap.api.services.geocoder.RegeocodeQuery
import com.amap.api.services.geocoder.RegeocodeResult
import com.example.chargelinkapp.data.model.Station
import com.example.chargelinkapp.data.model.StationStatus
import com.example.chargelinkapp.data.model.StationType
import com.example.chargelinkapp.data.repository.StationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import javax.inject.Inject

/**
 * 首页ViewModel
 * 管理首页相关的UI状态和业务逻辑
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val stationRepository: StationRepository,
    @ApplicationContext private val context: Context
) : ViewModel(), GeocodeSearch.OnGeocodeSearchListener {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    private var lastFetchParams: FetchParams? = null
    private var lastFetchTime: Long = 0
    
    // 使用 lazy 延迟初始化 GeocodeSearch，确保隐私合规已经设置完成
    private val geocodeSearch: GeocodeSearch? by lazy {
        // 在创建 GeocodeSearch 之前，再次确保隐私合规已设置
        ensurePrivacyCompliance()
        
        // 使用 try-catch 包装创建过程，如果失败则返回 null
        try {
            GeocodeSearch(context).apply {
                setOnGeocodeSearchListener(this@HomeViewModel)
            }
        } catch (e: Exception) {
            Log.e("HomeViewModel", "Failed to create GeocodeSearch: ${e.message}", e)
            // 如果创建失败，可能是隐私合规未正确设置，返回 null
            null
        }
    }
    
    /**
     * 确保隐私合规已设置（双重保险）
     * 针对 search SDK 的隐私合规设置
     */
    private fun ensurePrivacyCompliance() {
        try {
            // 1. 使用 AMapLocationClient 的方法设置隐私合规
            AMapLocationClient.updatePrivacyShow(context, true, true)
            AMapLocationClient.updatePrivacyAgree(context, true)
            
            // 2. 尝试使用 PrivacyUtils 类（适用于 search SDK 9.7.0+）
            try {
                val privacyUtilsClass = Class.forName("com.amap.api.services.core.PrivacyUtils")
                val updatePrivacyShowMethod = privacyUtilsClass.getMethod(
                    "updatePrivacyShow",
                    Context::class.java,
                    Boolean::class.java,
                    Boolean::class.java
                )
                val updatePrivacyAgreeMethod = privacyUtilsClass.getMethod(
                    "updatePrivacyAgree",
                    Context::class.java,
                    Boolean::class.java
                )
                updatePrivacyShowMethod.invoke(null, context, true, true)
                updatePrivacyAgreeMethod.invoke(null, context, true)
                Log.i("HomeViewModel", "Privacy compliance ensured using PrivacyUtils")
                return // 成功设置，直接返回
            } catch (e: ClassNotFoundException) {
                Log.d("HomeViewModel", "PrivacyUtils class not found, trying alternative methods")
            } catch (e: Exception) {
                Log.w("HomeViewModel", "PrivacyUtils method call failed: ${e.message}")
            }
            
            // 3. 尝试使用 GeocodeSearch 类本身的静态方法
            try {
                val geocodeSearchClass = Class.forName("com.amap.api.services.geocoder.GeocodeSearch")
                val updatePrivacyShowMethod = geocodeSearchClass.getMethod(
                    "updatePrivacyShow",
                    Context::class.java,
                    Boolean::class.java,
                    Boolean::class.java
                )
                val updatePrivacyAgreeMethod = geocodeSearchClass.getMethod(
                    "updatePrivacyAgree",
                    Context::class.java,
                    Boolean::class.java
                )
                updatePrivacyShowMethod.invoke(null, context, true, true)
                updatePrivacyAgreeMethod.invoke(null, context, true)
                Log.i("HomeViewModel", "Privacy compliance ensured using GeocodeSearch static methods")
                return
            } catch (e: Exception) {
                Log.d("HomeViewModel", "GeocodeSearch static methods not available: ${e.message}")
            }
            
            // 4. 尝试使用 search SDK 内部可能的类
            val possibleClasses = listOf(
                "com.amap.api.services.core.Services",
                "com.amap.api.col.s.bl", // 从错误堆栈看到的类
                "com.amap.api.services.core.ServiceSettings"
            )
            
            for (className in possibleClasses) {
                try {
                    val clazz = Class.forName(className)
                    val updatePrivacyShowMethod = clazz.getMethod(
                        "updatePrivacyShow",
                        Context::class.java,
                        Boolean::class.java,
                        Boolean::class.java
                    )
                    val updatePrivacyAgreeMethod = clazz.getMethod(
                        "updatePrivacyAgree",
                        Context::class.java,
                        Boolean::class.java
                    )
                    updatePrivacyShowMethod.invoke(null, context, true, true)
                    updatePrivacyAgreeMethod.invoke(null, context, true)
                    Log.i("HomeViewModel", "Privacy compliance ensured using $className")
                    return
                } catch (e: Exception) {
                    // 继续尝试下一个类
                }
            }
            
            Log.w("HomeViewModel", "Could not find search SDK privacy compliance method, using AMapLocationClient only")
        } catch (e: Exception) {
            Log.e("HomeViewModel", "Failed to ensure privacy compliance: ${e.message}", e)
        }
    }
    
    init {
        // 默认使用上海嘉定同济大学附近坐标，以便首次进入有数据
        fetchStationsForLocation(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, force = true)
        // 延迟初始化位置名称，确保 GeocodeSearch 在使用时才创建
        viewModelScope.launch {
            // 稍微延迟一下，确保 Application 的隐私合规设置已经完成
            kotlinx.coroutines.delay(100)
            updateLocationName(DEFAULT_LATITUDE, DEFAULT_LONGITUDE)
        }
    }
    
    fun onUserLocationUpdated(latitude: Double, longitude: Double) {
        fetchStationsForLocation(latitude, longitude)
        updateLocationName(latitude, longitude)
    }
    
    /**
     * 根据经纬度更新位置名称
     * 使用高德地图的地理编码服务
     */
    private fun updateLocationName(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(currentLocationName = "获取位置中...")
            
            try {
                val search = geocodeSearch
                if (search == null) {
                    Log.w("HomeViewModel", "GeocodeSearch is null, cannot update location name")
                    _uiState.value = _uiState.value.copy(currentLocationName = "上海市")
                    return@launch
                }
                
                // 创建逆地理编码查询
                val latLonPoint = LatLonPoint(latitude, longitude)
                val query = RegeocodeQuery(latLonPoint, 200f, GeocodeSearch.AMAP)
                
                // 发起逆地理编码请求
                search.getFromLocationAsyn(query)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "地理编码请求失败: ${e.message}", e)
                _uiState.value = _uiState.value.copy(currentLocationName = "上海市")
            }
        }
    }
    
    /**
     * 逆地理编码回调 - 成功
     */
    override fun onRegeocodeSearched(result: RegeocodeResult?, code: Int) {
        viewModelScope.launch {
            if (code == 1000 && result != null) {
                val regeocodeAddress = result.regeocodeAddress
                if (regeocodeAddress != null) {
                    // 只显示城市名称
                    val locationName = if (!regeocodeAddress.city.isNullOrBlank()) {
                        regeocodeAddress.city
                    } else {
                        // 如果城市为空，显示默认值
                        "上海市"
                    }
                    
                    _uiState.value = _uiState.value.copy(currentLocationName = locationName)
                    Log.d("HomeViewModel", "位置名称更新成功: $locationName")
                } else {
                    _uiState.value = _uiState.value.copy(currentLocationName = "上海市")
                }
            } else {
                Log.e("HomeViewModel", "逆地理编码失败，错误码: $code")
                _uiState.value = _uiState.value.copy(currentLocationName = "上海市")
            }
        }
    }
    
    /**
     * 地理编码回调 - 成功（正向地理编码，暂时用不到）
     */
    override fun onGeocodeSearched(result: GeocodeResult?, code: Int) {
        // 暂时不需要处理正向地理编码
    }
    
    private fun fetchStationsForLocation(
        latitude: Double,
        longitude: Double,
        force: Boolean = false
    ) {
        // 如果正在加载中，跳过新的请求（避免重复请求）
        if (_uiState.value.isLoading && !force) {
            return
        }
        
        val radiusKm = parseRadiusKm(_uiState.value.filters.distance)
        val params = FetchParams(latitude, longitude, radiusKm)
        
        // 检查是否应该跳过（距离不够或时间间隔太短）
        if (!force && shouldSkipFetch(params)) {
            _uiState.value = _uiState.value.copy(
                currentLatitude = latitude,
                currentLongitude = longitude
            )
            return
        }
        
        // 防抖：至少间隔10秒才允许新的请求（除非是强制请求）
        val currentTime = System.currentTimeMillis()
        if (!force && (currentTime - lastFetchTime) < 10_000) {
            return
        }
        
        lastFetchParams = params
        lastFetchTime = currentTime
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                currentLatitude = latitude,
                currentLongitude = longitude
            )
            
            stationRepository.getNearbyStations(latitude, longitude, radiusKm)
                .onSuccess { stations ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        allStations = stations,
                        filteredStations = filterStations(stations),
                        error = null
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "加载充电站失败"
                    )
                }
        }
    }
    
    /**
     * 设置搜索关键词（不立即搜索）
     */
    fun setSearchQuery(query: String) {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            searchQuery = query,
            error = null
        )
    }
    
    /**
     * 执行搜索
     */
    fun performSearch() {
        val currentState = _uiState.value
        val query = currentState.searchQuery
        
        if (query.isBlank()) {
            // 如果搜索关键词为空，隐藏搜索结果
            _uiState.value = currentState.copy(
                showSearchResults = false,
                searchResults = emptyList()
            )
            return
        }
        
        // 开始搜索，显示搜索加载状态
        _uiState.value = currentState.copy(
            isSearching = true,
            showSearchResults = true,
            error = null
        )
        
        viewModelScope.launch {
            stationRepository.searchChargingStations(query)
                .onSuccess { searchResults ->
                    // 更新独立的搜索结果
                    _uiState.value = currentState.copy(
                        searchResults = searchResults,
                        isSearching = false,
                        showSearchResults = true,
                        error = null
                    )
                }
                .onFailure { exception ->
                    // 搜索失败，显示错误但保持搜索结果显示
                    _uiState.value = currentState.copy(
                        isSearching = false,
                        error = "搜索失败：${exception.message}"
                    )
                }
        }
    }
    
    /**
     * 设置服务类型筛选
     */
    fun setServiceType(type: StationType) {
        val currentState = _uiState.value
        Log.d("HomeViewModel", "setServiceType: 当前类型=${currentState.serviceType}, 新类型=$type, 站点数量=${currentState.allStations.size}")
        
        // 创建新状态，先设置服务类型
        val newStateWithType = currentState.copy(serviceType = type)
        
        // 使用新的服务类型进行筛选
        val filteredStations = filterStationsWithState(newStateWithType, currentState.allStations)
        Log.d("HomeViewModel", "setServiceType: 使用新状态筛选后站点数量=${filteredStations.size}, 新服务类型=${newStateWithType.serviceType}")
        
        // 更新完整的UI状态
        val finalState = newStateWithType.copy(filteredStations = filteredStations)
        _uiState.value = finalState
        Log.d("HomeViewModel", "setServiceType: UI状态已更新，新状态hash=${finalState.hashCode()}")
    }
    
    /**
     * 设置筛选条件
     */
    fun setFilters(
        distance: String? = null,
        status: String? = null,
        sortBy: String? = null
    ) {
        val currentState = _uiState.value
        val newFilters = currentState.filters.copy(
            distance = distance ?: currentState.filters.distance,
            status = status ?: currentState.filters.status,
            sortBy = sortBy ?: currentState.filters.sortBy
        )
        val newState = currentState.copy(filters = newFilters)
        val filteredStations = filterStationsWithState(newState, currentState.allStations)
        
        _uiState.value = newState.copy(filteredStations = filteredStations)
        
        if (distance != null && distance != currentState.filters.distance) {
            val lat = currentState.currentLatitude
            val lng = currentState.currentLongitude
            if (lat != null && lng != null) {
                fetchStationsForLocation(lat, lng, force = true)
            }
        }
    }
    
    /**
     * 重置筛选条件
     */
    fun resetFilters() {
        val currentState = _uiState.value
        val newState = currentState.copy(filters = FilterOptions())
        val filteredStations = filterStationsWithState(newState, currentState.allStations)
        
        _uiState.value = newState.copy(filteredStations = filteredStations)
        
        val lat = currentState.currentLatitude
        val lng = currentState.currentLongitude
        if (lat != null && lng != null) {
            fetchStationsForLocation(lat, lng, force = true)
        }
    }
    
    /**
     * 设置视图模式（地图/列表）
     */
    fun setViewMode(mode: ViewMode) {
        _uiState.value = _uiState.value.copy(viewMode = mode)
    }
    
    /**
     * 设置选中的站点
     */
    fun setSelectedStation(station: Station?) {
        _uiState.value = _uiState.value.copy(selectedStation = station)
    }
    
    /**
     * 切换收藏状态
     */
    fun toggleFavorite(stationId: Int) {
        val currentState = _uiState.value
        val newFavorites = if (currentState.favorites.contains(stationId)) {
            currentState.favorites - stationId
        } else {
            currentState.favorites + stationId
        }
        _uiState.value = currentState.copy(favorites = newFavorites)
    }
    
    /**
     * 显示/隐藏筛选面板
     */
    fun setShowFilter(show: Boolean) {
        _uiState.value = _uiState.value.copy(showFilter = show)
    }
    
    /**
     * 显示/隐藏搜索结果
     */
    fun setShowSearchResults(show: Boolean) {
        _uiState.value = _uiState.value.copy(showSearchResults = show)
    }
    
    /**
     * 筛选站点
     */
    private fun filterStations(stations: List<Station>): List<Station> {
        return filterStationsWithState(_uiState.value, stations)
    }

    /**
     * 使用指定状态筛选站点
     */
    private fun filterStationsWithState(state: HomeUiState, stations: List<Station>): List<Station> {
        var filtered = stations
        
        Log.d("HomeViewModel", "filterStationsWithState: 开始筛选，总站点数=${stations.size}, 服务类型=${state.serviceType}, 搜索查询='${state.searchQuery}'")
        
        // 搜索筛选
        if (state.searchQuery.isNotBlank()) {
            val query = state.searchQuery.lowercase()
            filtered = filtered.filter { station ->
                station.name.lowercase().contains(query) ||
                station.address.lowercase().contains(query)
            }
            Log.d("HomeViewModel", "filterStationsWithState: 搜索筛选后，站点数=${filtered.size}")
        }
        
        // 服务类型筛选
        val beforeTypeFilter = filtered.size
        filtered = filtered.filter { station ->
            val result = when (state.serviceType) {
                // 筛选“充电桩”时：只看充电能力的站，包括 integrated
                StationType.CHARGING -> station.type == StationType.CHARGING || station.type == StationType.INTEGRATED
                // 筛选“换电柜”时：只看换电能力的站，包括 integrated
                StationType.SWAP -> station.type == StationType.SWAP || station.type == StationType.INTEGRATED
                // UI 中目前不会直接选择 INTEGRATED，这里兜底
                StationType.INTEGRATED -> station.type == StationType.CHARGING ||station.type == StationType.INTEGRATED
            }
            Log.d("HomeViewModel", "filterStationsWithState: 站点 ${station.name} (类型=${station.type}) -> $result")
            result
        }
        Log.d("HomeViewModel", "filterStationsWithState: 服务类型筛选后，站点数=${filtered.size} (之前=$beforeTypeFilter)")
        
        // 距离筛选
        val maxDistance = when (state.filters.distance) {
            "1km" -> 1000
            "3km" -> 3000
            "5km" -> 5000
            else -> Int.MAX_VALUE
        }
        filtered = filtered.filter { it.distance <= maxDistance }
        
        // 状态筛选
        if (state.filters.status == "available") {
            filtered = filtered.filter { it.status == StationStatus.AVAILABLE }
        }
        
        // 排序
        filtered = when (state.filters.sortBy) {
            "distance" -> filtered.sortedBy { it.distance }
            "price" -> filtered.sortedBy { station ->
                if (station.type == StationType.CHARGING) {
                    station.chargingPrice ?: Double.MAX_VALUE
                } else {
                    station.swapPrice ?: Double.MAX_VALUE
                }
            }
            else -> filtered
        }
        
        return filtered
    }
    private fun parseRadiusKm(distance: String): Int {
        return when (distance) {
            "1km" -> 1
            "3km" -> 3
            "5km" -> 5
            else -> 5
        }
    }
    
    private fun shouldSkipFetch(params: FetchParams): Boolean {
        val lastParams = lastFetchParams ?: return false
        if (lastParams.radiusKm != params.radiusKm) return false
        val distance = calculateDistanceMeters(
            lastParams.latitude,
            lastParams.longitude,
            params.latitude,
            params.longitude
        )
        return distance < LOCATION_THRESHOLD_METERS
    }
    
    private fun calculateDistanceMeters(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Double {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLng / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }
    
    private data class FetchParams(
        val latitude: Double,
        val longitude: Double,
        val radiusKm: Int
    )
    
    companion object {
        private const val LOCATION_THRESHOLD_METERS = 80.0
        // 与地图默认位置保持一致：同济大学嘉定校区附近
        private const val DEFAULT_LATITUDE = 31.285646
        private const val DEFAULT_LONGITUDE = 121.214734
    }
}

/**
 * 首页UI状态
 */
data class HomeUiState(
    val isLoading: Boolean = false,
    val allStations: List<Station> = emptyList(),
    val filteredStations: List<Station> = emptyList(),
    val searchQuery: String = "",
    val serviceType: StationType = StationType.CHARGING,
    val viewMode: ViewMode = ViewMode.MAP,
    val selectedStation: Station? = null,
    val favorites: Set<Int> = emptySet(),
    val showFilter: Boolean = false,
    val filters: FilterOptions = FilterOptions(),
    val error: String? = null,
    val currentLatitude: Double? = null,
    val currentLongitude: Double? = null,
    val currentLocationName: String = "获取位置中...", // 当前位置名称
    // 独立的搜索结果
    val searchResults: List<Station> = emptyList(),
    val showSearchResults: Boolean = false,
    val isSearching: Boolean = false
)

/**
 * 视图模式
 */
enum class ViewMode {
    MAP,
    LIST
}

/**
 * 筛选选项
 */
data class FilterOptions(
    val distance: String = "3km", // 1km, 3km, 5km
    val status: String = "all", // all, available
    val sortBy: String = "distance" // distance, price
)

