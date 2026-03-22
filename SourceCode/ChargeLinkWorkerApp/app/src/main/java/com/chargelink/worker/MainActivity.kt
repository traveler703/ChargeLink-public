package com.chargelink.worker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chargelink.worker.data.models.WorkOrder
import com.chargelink.worker.service.LocationUploadService
import com.chargelink.worker.ui.home.HomePage
import com.chargelink.worker.ui.profile.ProfilePage
import com.chargelink.worker.ui.theme.ChargeLinkWorkerAppTheme
import com.chargelink.worker.ui.workorder.WorkOrderDetail
import com.chargelink.worker.ui.workorder.WorkOrdersPage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChargeLinkWorkerAppTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(BottomNavTab.Home) }
    var selectedWorkOrder by remember { mutableStateOf<WorkOrder?>(null) }

    val context = LocalContext.current
    val stations by viewModel.stations.collectAsState()
    val workOrders by viewModel.workOrders.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val maintenanceRecords by viewModel.maintenanceRecords.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.error.collectAsState()
    val loginSuccess by viewModel.loginSuccess.collectAsState()
    val staffId by viewModel.staffId.collectAsState()

    // 登录成功后启动位置上传服务（需要先检查权限）
    LaunchedEffect(staffId) {
        try {
            if (staffId != null && staffId!! > 0) {
                // 检查位置权限
                val hasLocationPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.ACCESS_FINE_LOCATION
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                
                if (hasLocationPermission) {
                    // 后端服务地址
                    val baseUrl = "http://120.55.5.73:8080/"
                    LocationUploadService.start(context, staffId!!, baseUrl)
                } else {
                    android.util.Log.w("MainActivity", "位置权限未授予，跳过启动定位服务")
                }
            } else {
                LocationUploadService.stop(context)
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "启动定位服务失败", e)
        }
    }

    // 退出登录时停止服务
    DisposableEffect(Unit) {
        onDispose {
            try {
                LocationUploadService.stop(context)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                BottomNavTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    BottomNavTab.Home -> Icons.Default.Home
                                    BottomNavTab.WorkOrders -> Icons.Default.List
                                    BottomNavTab.Profile -> Icons.Default.Person
                                },
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = when (tab) {
                                    BottomNavTab.Home -> stringResource(R.string.home)
                                    BottomNavTab.WorkOrders -> stringResource(R.string.work_orders)
                                    BottomNavTab.Profile -> stringResource(R.string.profile)
                                }
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                BottomNavTab.Home -> {
                    HomePage(
                        stations = stations,
                        workOrders = workOrders,
                        onWorkOrderClick = { selectedWorkOrder = it }
                    )
                }
                BottomNavTab.WorkOrders -> {
                    WorkOrdersPage(
                        workOrders = workOrders,
                        isLoading = isLoading,
                        onWorkOrderClick = { selectedWorkOrder = it },
                        onRefresh = { viewModel.refreshWorkOrders() }
                    )
                }
                BottomNavTab.Profile -> {
                    ProfilePage(
                        profile = userProfile,
                        maintenanceRecords = maintenanceRecords,
                        workOrders = workOrders,
                        isLoggedIn = userProfile.id.isNotBlank(),
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        loginSuccess = loginSuccess,
                        onLogin = { phone, password -> viewModel.login(phone, password) },
                        onProfileUpdate = { viewModel.updateProfile(it) },
                        onUpdatePassword = { newPassword -> viewModel.updatePassword(newPassword) },
                        onClearLoginSuccess = { viewModel.clearLoginSuccess() },
                        onLogout = { viewModel.logout() }
                    )
                }
            }
        }
    }

    // 工单详情
    selectedWorkOrder?.let { workOrder ->
        WorkOrderDetail(
            workOrder = workOrder,
            onClose = { selectedWorkOrder = null },
            onStatusUpdate = { id, status, partsRequest ->
                viewModel.updateWorkOrderStatus(id, status, partsRequest)
            },
            onCompleteWorkOrder = { id, resolutionDetails ->
                viewModel.completeWorkOrder(id, resolutionDetails)
            },
            getStationInfo = { stationId, deviceId, deviceType ->
                viewModel.getStationInfo(stationId, deviceId, deviceType)
            },
            getFeedbacksByOrderNo = { orderNo ->
                viewModel.getFeedbacksByOrderNo(orderNo)
            }
        )
    }
}

enum class BottomNavTab {
    Home, WorkOrders, Profile
}

