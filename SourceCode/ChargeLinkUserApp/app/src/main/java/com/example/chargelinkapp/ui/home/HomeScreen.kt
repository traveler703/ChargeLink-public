package com.example.chargelinkapp.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.chargelinkapp.data.model.Station
import com.example.chargelinkapp.data.model.StationStatus
import com.example.chargelinkapp.data.model.StationType
import com.example.chargelinkapp.ui.viewmodel.HomeViewModel
import com.example.chargelinkapp.ui.viewmodel.ViewMode
import com.example.chargelinkapp.utils.ScreenUtils
import com.example.chargelinkapp.utils.rememberScreenInfo
import androidx.compose.material.icons.filled.Error
import androidx.compose.runtime.LaunchedEffect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    onNavigate: (String, Station?) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val screenInfo = rememberScreenInfo()
    
    // 定位权限状态
    val fineLocationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val coarseLocationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_COARSE_LOCATION)
    
    // 动态检查是否已有权限（不使用 remember，以便响应权限状态变化）
    val hasLocationPermission = fineLocationPermissionState.status.isGranted || 
                                 coarseLocationPermissionState.status.isGranted ||
                                 ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                                 ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    
    // 权限请求提示状态
    var showPermissionRationale by remember { mutableStateOf(false) }
    var showPermissionDenied by remember { mutableStateOf(false) }
    
    // 权限请求逻辑
    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            if (fineLocationPermissionState.status.shouldShowRationale) {
                showPermissionRationale = true
            } else {
                fineLocationPermissionState.launchPermissionRequest()
            }
        }
    }
    
    // 权限被拒绝后的处理
    LaunchedEffect(fineLocationPermissionState.status.isGranted, coarseLocationPermissionState.status.isGranted) {
        if (!fineLocationPermissionState.status.isGranted && !coarseLocationPermissionState.status.isGranted && 
            !fineLocationPermissionState.status.shouldShowRationale) {
            showPermissionDenied = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 权限请求对话框
        if (showPermissionRationale) {
            AlertDialog(
                onDismissRequest = { showPermissionRationale = false },
                title = { Text("需要定位权限") },
                text = { Text("为了显示您的当前位置并在地图上提供导航功能，应用需要访问您的位置信息。") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showPermissionRationale = false
                            fineLocationPermissionState.launchPermissionRequest()
                        }
                    ) {
                        Text("确定")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showPermissionRationale = false }
                    ) {
                        Text("取消")
                    }
                }
            )
        }
        
        // 权限被拒绝提示
        if (showPermissionDenied) {
            AlertDialog(
                onDismissRequest = { showPermissionDenied = false },
                title = { Text("定位权限被拒绝") },
                text = { Text("无法获取您的位置信息。您可以在系统设置中手动开启定位权限。") },
                confirmButton = {
                    TextButton(
                        onClick = { showPermissionDenied = false }
                    ) {
                        Text("知道了")
                    }
                }
            )
        }
        
        // App Bar with Search
        AppBar(
            searchQuery = uiState.searchQuery,
            onSearchQueryChange = { viewModel.setSearchQuery(it) },
            onNotificationClick = { onNavigate("notifications", null) },
            onSearchClick = { viewModel.performSearch() },
            currentLocationName = uiState.currentLocationName
        )
        
        // Search Results Overlay
        if (uiState.showSearchResults) {
            SearchResultsOverlay(
                searchResults = uiState.searchResults,
                isSearching = uiState.isSearching,
                searchQuery = uiState.searchQuery,
                onResultClick = { station ->
                    viewModel.setSelectedStation(station)
                    viewModel.setShowSearchResults(false) // 点击结果后隐藏搜索结果
                },
                onClose = { viewModel.setShowSearchResults(false) }
            )
        }
        
        // Service Type Quick Filter
        ServiceTypeFilter(
            serviceType = uiState.serviceType,
            onServiceTypeChange = { viewModel.setServiceType(it) },
            stationCount = uiState.filteredStations.size
        )
        
        // View Mode Toggle
        ViewModeToggle(
            viewMode = uiState.viewMode,
            onViewModeChange = { viewModel.setViewMode(it) },
            onFilterClick = { viewModel.setShowFilter(true) }
        )
        
        // Map/List Content - 使用动态计算的高度以适应不同屏幕
        val mapHeight = remember(screenInfo.availableHeightDp) {
            (screenInfo.availableHeightDp.value * 0.7f).coerceIn(300f, 600f).dp
        }
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 300.dp, max = mapHeight) // 动态设置高度范围
                .weight(1f, fill = false) // 允许内容决定最终高度
        ) {
            if (uiState.isLoading) {
                // 显示加载状态
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "正在搜索充电站...",
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            } else if (uiState.error != null) {
                // 显示错误状态
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "错误",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = uiState.error ?: "未知错误",
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280)
                        )
                        Button(
                            onClick = {
                                // 重试搜索
                                if (uiState.searchQuery.isNotBlank()) {
                                    viewModel.performSearch()
                                } else {
                                    val lat = uiState.currentLatitude
                                    val lng = uiState.currentLongitude
                                    if (lat != null && lng != null) {
                                        viewModel.onUserLocationUpdated(lat, lng)
                                    }
                                }
                            }
                        ) {
                            Text("重试")
                        }
                    }
                }
            } else if (uiState.filteredStations.isEmpty() && uiState.searchQuery.isNotBlank()) {
                // 搜索无结果
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "无结果",
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "未找到匹配的充电站",
                            fontSize = 16.sp,
                            color = Color(0xFF6B7280)
                        )
                        Text(
                            text = "试试其他关键词或检查网络连接",
                            fontSize = 12.sp,
                            color = Color(0xFF9CA3AF)
                        )
                    }
                }
            } else {
                // 正常显示内容
                if (uiState.viewMode == ViewMode.MAP) {
                    MapView(
                        stations = uiState.filteredStations,
                        selectedStation = uiState.selectedStation,
                        serviceType = uiState.serviceType,
                        favorites = uiState.favorites,
                        hasLocationPermission = hasLocationPermission || fineLocationPermissionState.status.isGranted || coarseLocationPermissionState.status.isGranted,
                        onStationClick = { viewModel.setSelectedStation(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onUserLocationChange = { lat, lng ->
                            viewModel.onUserLocationUpdated(lat, lng)
                        },
                        onRequestLocationPermission = {
                            if (fineLocationPermissionState.status.shouldShowRationale) {
                                showPermissionRationale = true
                            } else {
                                fineLocationPermissionState.launchPermissionRequest()
                            }
                        }
                    )
                } else {
                    ListView(
                        stations = uiState.filteredStations,
                        favorites = uiState.favorites,
                        onStationClick = { viewModel.setSelectedStation(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onNavigate = { route, station -> onNavigate(route, station) }
                    )
                }
            }
        }
        
        // Station Detail Bottom Sheet
        uiState.selectedStation?.let { station ->
            StationDetailSheet(
                station = station,
                isFavorite = uiState.favorites.contains(station.id),
                onDismiss = { viewModel.setSelectedStation(null) },
                onToggleFavorite = { viewModel.toggleFavorite(station.id) },
                onViewDetail = { onNavigate("stationDetail", uiState.selectedStation) },
                onNavigate = { onNavigate("qrScanner", null) }
            )
        }
        
        // Filter Sheet
        if (uiState.showFilter) {
            FilterSheet(
                filters = uiState.filters,
                onFiltersChange = { distance, status, sortBy ->
                    viewModel.setFilters(distance, status, sortBy)
                },
                onReset = { viewModel.resetFilters() },
                onDismiss = { viewModel.setShowFilter(false) }
            )
        }
    }
}

@Composable
fun AppBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNotificationClick: () -> Unit,
    onSearchClick: () -> Unit,
    currentLocationName: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { /* TODO: 选择城市 */ }
            ) {
                Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "位置",
                tint = Color(0xFF1E90FF),
                modifier = Modifier.size(14.dp)  // 从16dp减小到14dp
            )
                Spacer(modifier = Modifier.width(3.dp))  // 从4dp减小到3dp
                Text(
                    text = currentLocationName,
                    fontSize = 12.sp,  // 从14sp减小到12sp
                    color = Color(0xFF111827)
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Color(0xFF111827),
                    modifier = Modifier.size(14.dp)  // 从16dp减小到14dp
                )
            }
            
            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier.size(32.dp)  // 添加固定大小控制整体高度
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "通知",
                        tint = Color(0xFF111827),
                        modifier = Modifier.size(18.dp)  // 从默认大小减小到18dp
                    )
                    // Notification badge
                    Box(
                        modifier = Modifier
                            .size(6.dp)  // 从8dp减小到6dp
                            .background(Color(0xFFEF4444), RoundedCornerShape(3.dp))  // 圆角从4dp减小到3dp
                            .align(Alignment.TopEnd)
                            .offset(x = 3.dp, y = (-3).dp)  // 偏移量从4dp减小到3dp
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(0.dp))
        
        // Search Bar with Search Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Input
            Row(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFFF3F4F6), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 0.dp),  // 减小上下内边距从10dp到6dp
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "搜索",
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))  // 间距从8dp减小到6dp
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("搜索站点或地址...", fontSize = 14.sp, color = Color(0xFF9CA3AF)) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "清除",
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            
            // Search Button
            if (searchQuery.isNotEmpty()) {
                Button(
                    onClick = onSearchClick,
                    modifier = Modifier.size(48.dp),  // 从48dp减小到40dp
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E90FF),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "搜索",
                        modifier = Modifier.size(18.dp)  // 从20dp减小到18dp
                    )
                }
            }
        }
    }
    
    Divider(color = Color(0xFFE5E7EB))
}

@Composable
fun SearchResultsOverlay(
    searchResults: List<Station>,
    isSearching: Boolean,
    searchQuery: String,
    onResultClick: (Station) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp)
    ) {
        Column {
            // 搜索结果标题和关闭按钮
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "搜索结果 (${searchResults.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF111827)
                )
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "关闭",
                        tint = Color(0xFF6B7280)
                    )
                }
            }
            
            when {
                isSearching -> {
                    // 搜索中状态
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "正在搜索...",
                                fontSize = 14.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }
                }
                searchResults.isEmpty() -> {
                    // 无结果状态
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "无结果",
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "未找到匹配的充电站",
                                fontSize = 14.sp,
                                color = Color(0xFF6B7280)
                            )
                            Text(
                                text = "试试其他关键词",
                                fontSize = 12.sp,
                                color = Color(0xFF9CA3AF)
                            )
                        }
                    }
                }
                else -> {
                    // 显示搜索结果列表
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(searchResults) { station ->
                            SearchResultItem(
                                station = station,
                                onClick = { onResultClick(station) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultItem(
    station: Station,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF9FAFB)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 站点类型图标
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = when (station.type) {
                            StationType.CHARGING -> Color(0xFF1E90FF)
                            StationType.SWAP -> Color(0xFF32CD32)
                            StationType.INTEGRATED -> Color(0xFF8A2BE2)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (station.type) {
                        StationType.CHARGING -> Icons.Default.Bolt
                        StationType.SWAP -> Icons.Default.BatteryChargingFull
                        StationType.INTEGRATED -> Icons.Default.EvStation
                    },
                    contentDescription = when (station.type) {
                        StationType.CHARGING -> "充电桩"
                        StationType.SWAP -> "换电柜"
                        StationType.INTEGRATED -> "综合站"
                    },
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            // 站点信息
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = station.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF111827),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = station.address,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 状态
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = when (station.status) {
                                    StationStatus.AVAILABLE -> Color(0xFF10B981)
                                    StationStatus.OCCUPIED -> Color(0xFFF59E0B)
                                    StationStatus.FAULT -> Color(0xFFEF4444)
                                },
                                shape = RoundedCornerShape(3.dp)
                            )
                    )
                    Text(
                        text = when (station.status) {
                            StationStatus.AVAILABLE -> "空闲"
                            StationStatus.OCCUPIED -> "占用中"
                            StationStatus.FAULT -> "故障"
                        },
                        fontSize = 11.sp,
                        color = when (station.status) {
                            StationStatus.AVAILABLE -> Color(0xFF10B981)
                            StationStatus.OCCUPIED -> Color(0xFFF59E0B)
                            StationStatus.FAULT -> Color(0xFFEF4444)
                        }
                    )
                }
            }
            
            // 箭头图标
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "查看详情",
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ServiceTypeFilter(
    serviceType: StationType,
    onServiceTypeChange: (StationType) -> Unit,
    stationCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 6.dp),  // 从8dp减小到6dp  // 从12dp减小到8dp
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "服务类型:",
            fontSize = 14.sp,
            color = Color(0xFF6B7280),
            modifier = Modifier.padding(end = 10.dp)  // 从12dp减小到10dp
        )
        
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 充电桩按钮
            Button(
                onClick = { 
                    Log.d("HomeScreen", "充电桩按钮被点击")
                    onServiceTypeChange(StationType.CHARGING) 
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (serviceType == StationType.CHARGING) {
                        Color(0xFF1E90FF)
                    } else {
                        Color(0xFFF3F4F6)
                    }
                ),
                shape = RoundedCornerShape(8.dp),
                elevation = if (serviceType == StationType.CHARGING) {
                    ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                } else {
                    ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "充电桩",
                    tint = if (serviceType == StationType.CHARGING) Color.White else Color(0xFF6B7280),
                    modifier = Modifier.size(14.dp)  // 从16dp减小到14dp
                )
                Spacer(modifier = Modifier.width(3.dp))  // 从4dp减小到3dp
                Text(
                    text = "充电桩",
                    fontSize = 12.sp,  // 从14sp减小到12sp
                    color = if (serviceType == StationType.CHARGING) Color.White else Color(0xFF6B7280)
                )
            }
            
            // 换电柜按钮
            Button(
                onClick = { 
                    Log.d("HomeScreen", "换电柜按钮被点击")
                    onServiceTypeChange(StationType.SWAP) 
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (serviceType == StationType.SWAP) {
                        Color(0xFF32CD32)
                    } else {
                        Color(0xFFF3F4F6)
                    }
                ),
                shape = RoundedCornerShape(8.dp),
                elevation = if (serviceType == StationType.SWAP) {
                    ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                } else {
                    ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.BatteryChargingFull,
                    contentDescription = "换电柜",
                    tint = if (serviceType == StationType.SWAP) Color.White else Color(0xFF6B7280),
                    modifier = Modifier.size(14.dp)  // 从16dp减小到14dp
                )
                Spacer(modifier = Modifier.width(3.dp))  // 从4dp减小到3dp
                Text(
                    text = "换电柜",
                    fontSize = 12.sp,  // 从14sp减小到12sp
                    color = if (serviceType == StationType.SWAP) Color.White else Color(0xFF6B7280)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${stationCount}个",
            fontSize = 12.sp,
            color = Color(0xFF9CA3AF)
        )
    }
    
    Divider(color = Color(0xFFE5E7EB))
}

@Composable
fun ViewModeToggle(
    viewMode: ViewMode,
    onViewModeChange: (ViewMode) -> Unit,
    onFilterClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // View mode buttons
        Row(
            modifier = Modifier
                .background(Color(0xFFF3F4F6), RoundedCornerShape(7.dp))
                .padding(0.dp),  // 从4dp减小到3dp
            horizontalArrangement = Arrangement.spacedBy(0.dp)  // 从4dp减小到3dp
        ) {
            Button(
                onClick = { onViewModeChange(ViewMode.MAP) },
                modifier = Modifier.padding(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewMode == ViewMode.MAP) {
                        Color.White
                    } else {
                        Color.Transparent
                    }
                ),
                elevation = if (viewMode == ViewMode.MAP) {
                    ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                } else {
                    ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                },
                shape = RoundedCornerShape(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = "地图",
                    tint = if (viewMode == ViewMode.MAP) Color(0xFF1E90FF) else Color(0xFF6B7280),
                    modifier = Modifier.size(12.dp)  // 从16dp减小到14dp
                )
                Spacer(modifier = Modifier.width(2.dp))  // 从4dp减小到3dp
                Text(
                    text = "地图",
                    fontSize = 12.sp,  // 从14sp减小到12sp
                    color = if (viewMode == ViewMode.MAP) Color(0xFF1E90FF) else Color(0xFF6B7280)
                )
            }
            
            Button(
                onClick = { onViewModeChange(ViewMode.LIST) },
                modifier = Modifier.padding(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewMode == ViewMode.LIST) {
                        Color.White
                    } else {
                        Color.Transparent
                    }
                ),
                elevation = if (viewMode == ViewMode.LIST) {
                    ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                } else {
                    ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                },
                shape = RoundedCornerShape(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = "列表",
                    tint = if (viewMode == ViewMode.LIST) Color(0xFF1E90FF) else Color(0xFF6B7280),
                    modifier = Modifier.size(12.dp)  // 从16dp减小到14dp
                )
                Spacer(modifier = Modifier.width(2.dp))  // 从4dp减小到3dp
                Text(
                    text = "列表",
                    fontSize = 12.sp,  // 从14sp减小到12sp
                    color = if (viewMode == ViewMode.LIST) Color(0xFF1E90FF) else Color(0xFF6B7280)
                )
            }
        }
        
        // Filter button
        Button(
            onClick = onFilterClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1E90FF).copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = "筛选",
                tint = Color(0xFF1E90FF),
                modifier = Modifier.size(12.dp)  // 从16dp减小到14dp
            )
            Spacer(modifier = Modifier.width(1.dp))  // 从4dp减小到3dp
            Text(
                text = "筛选",
                fontSize = 12.sp,  // 从14sp减小到12sp
                color = Color(0xFF1E90FF)
            )
        }
    }
    
    Divider(color = Color(0xFFE5E7EB))
}

