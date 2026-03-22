package com.example.chargelinkapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chargelinkapp.R
import com.example.chargelinkapp.data.model.Station
import com.example.chargelinkapp.ui.explore.ExploreScreen
import com.example.chargelinkapp.ui.mine.MineScreen
import com.example.chargelinkapp.ui.mine.PackageScreen
import com.example.chargelinkapp.ui.mine.OrdersScreen
import com.example.chargelinkapp.ui.mine.FaultReportScreen
import com.example.chargelinkapp.ui.mine.SettingsScreen
import com.example.chargelinkapp.ui.mine.AboutScreen
import com.example.chargelinkapp.ui.mine.HelpCenterScreen
import com.example.chargelinkapp.ui.mine.EditProfileScreen
import com.example.chargelinkapp.ui.orders.OrdersTabScreen
import com.example.chargelinkapp.ui.home.HomeScreen
import com.example.chargelinkapp.ui.station.StationDetailScreen
import com.example.chargelinkapp.ui.recharge.QRScannerScreen
import com.example.chargelinkapp.ui.recharge.ChargingScreen
import com.example.chargelinkapp.ui.recharge.PaymentDialog
import com.example.chargelinkapp.ui.recharge.ErrorDialog
import com.example.chargelinkapp.ui.recharge.BatterySwapScreen
import com.example.chargelinkapp.ui.recharge.DoorOpenDialog
import com.example.chargelinkapp.ui.recharge.SwapOrderDetailScreen
import com.example.chargelinkapp.ui.viewmodel.RechargeViewModel
import com.example.chargelinkapp.ui.viewmodel.BatterySwapViewModel
import com.example.chargelinkapp.ui.viewmodel.StartRechargeState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator

sealed class BottomNavItem(val title: String, val icon: Int) {
    object Home : BottomNavItem("首页", R.drawable.ic_home)
    object Explore : BottomNavItem("探索", R.drawable.ic_explore)
    object Power : BottomNavItem("用电", R.drawable.ic_power)
    object Order : BottomNavItem("订单", R.drawable.ic_order)
    object Mine : BottomNavItem("我的", R.drawable.ic_mine)
}

@Composable
fun MainScreen(
    selectedTab: BottomNavItem = BottomNavItem.Mine,
    userId: Long = 8L // 临时硬编码，后续应从登录状态获取
) {
    var currentTab by remember { mutableStateOf(selectedTab) }
    var mineRoute by remember { mutableStateOf<String?>(null) }
    var navigationRoute by remember { mutableStateOf<String?>(null) }
    var selectedStation by remember { mutableStateOf<Station?>(null) }
    
    // 充电相关状态
    var showQRScanner by remember { mutableStateOf(false) }
    var showStartRechargeDialog by remember { mutableStateOf(false) }
    var scannedDeviceCode by remember { mutableStateOf<String?>(null) }
    val rechargeViewModel: RechargeViewModel = viewModel()
    val currentOrder by rechargeViewModel.currentOrder.collectAsState()
    val pendingPaymentOrder by rechargeViewModel.pendingPaymentOrder.collectAsState()
    val errorMessage by rechargeViewModel.errorMessage.collectAsState()
    val startRechargeState by rechargeViewModel.startRechargeState.collectAsState()
    val context = LocalContext.current
    
    // 换电相关状态
    var showBatterySwap by remember { mutableStateOf(false) }
    var currentCabinetId by remember { mutableStateOf<Long?>(null) }
    val batterySwapViewModel: BatterySwapViewModel = viewModel()
    val swapOrder by batterySwapViewModel.currentSwapOrder.collectAsState()
    val selectedSlotId by batterySwapViewModel.selectedSlotId.collectAsState()
    val selectedSlotNumber by batterySwapViewModel.selectedSlotNumber.collectAsState()
    val swapErrorMessage by batterySwapViewModel.errorMessage.collectAsState()
    var showDoorOpenDialog by remember { mutableStateOf(false) }
    var isReturnOperation by remember { mutableStateOf(false) }
    var showSwapOrderDetail by remember { mutableStateOf(false) }
    
    // 监听错误消息
    LaunchedEffect(errorMessage) {
        // 错误消息会在ErrorDialog中显示
    }
    
    // 监听开始充电状态
    LaunchedEffect(startRechargeState) {
        when (val state = startRechargeState) {
            is StartRechargeState.Loading -> {
                Toast.makeText(context, "正在开始充电...", Toast.LENGTH_SHORT).show()
            }
            is StartRechargeState.Success -> {
                Toast.makeText(context, "充电已开始", Toast.LENGTH_SHORT).show()
                rechargeViewModel.resetStartRechargeState()
            }
            is StartRechargeState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                rechargeViewModel.resetStartRechargeState()
            }
            else -> {}
        }
    }
    
    // 注释掉自动加载用户订单的逻辑，用户需要手动去订单页面查看进行中订单
    // LaunchedEffect(Unit) {
    //     // 初始化时加载用户订单
    //     rechargeViewModel.loadUserOrders(userId)
    // }
    
    Scaffold(
        bottomBar = {
            if (navigationRoute == null) {
                CustomBottomNavigationBar(
                    currentTab = currentTab,
                    onTabSelected = { item ->
                        if (item == BottomNavItem.Power) {
                            // 点击"用电"按钮，显示二维码扫描界面
                            showQRScanner = true
                        } else {
                            // 关闭扫描界面（如果打开的话）
                            showQRScanner = false
                            showBatterySwap = false
                            currentTab = item
                            if (item == BottomNavItem.Mine) {
                                mineRoute = null
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            // 注释掉应用启动时自动加载订单的逻辑
            // 但保留扫码开始充电后显示充电界面的功能
            // 当 currentOrder 不为空时（用户刚扫码开始充电），显示充电界面
            currentOrder?.let { order ->
                ChargingScreen(
                    order = order,
                    onEndCharging = {
                        rechargeViewModel.endRecharge(order.orderId, userId)
                    },
                    onBack = {
                        rechargeViewModel.clearCurrentOrder()
                    }
                )
                return@Box
            }

            
            // 换电订单详情界面
            if (showSwapOrderDetail && swapOrder != null) {
                SwapOrderDetailScreen(
                    order = swapOrder!!,
                    onBack = {
                        showSwapOrderDetail = false
                        batterySwapViewModel.clearCurrentOrder()
                    }
                )
                return@Box
            }
            
            // 换电选择界面
            if (showBatterySwap && currentCabinetId != null) {
                BatterySwapScreen(
                    cabinetId = currentCabinetId!!,
                    userId = userId,
                    onBack = {
                        showBatterySwap = false
                        currentCabinetId = null
                    },
                    onTakeBattery = {
                        // 取电池操作已在ViewModel中处理
                    },
                    onReturnBattery = {
                        // 还电池操作已在ViewModel中处理
                    },
                    viewModel = batterySwapViewModel
                )
                return@Box
            }
            
            // 二维码扫描界面
            if (showQRScanner) {
                QRScannerScreen(
                    onScanResult = { deviceCode ->
                        showQRScanner = false
                        if (deviceCode.startsWith("CP")) {
                            // 充电操作：显示确认对话框
                            scannedDeviceCode = deviceCode
                            showStartRechargeDialog = true
                        } else if (deviceCode.startsWith("SC")) {
                            // 换电操作
                            val cabinetId = batterySwapViewModel.extractCabinetId(deviceCode)
                            if (cabinetId != null) {
                                currentCabinetId = cabinetId
                                showBatterySwap = true
                            } else {
                                rechargeViewModel.setError("无效的设备编号格式")
                            }
                        } else {
                            // 无效的设备编号
                            rechargeViewModel.setError("无效的设备编号，必须以CP或SC开头")
                        }
                    },
                    onBack = {
                        showQRScanner = false
                    }
                )
                return@Box
            }
            
            when (navigationRoute) {
                "stationDetail" -> {
                    selectedStation?.let { station ->
                        StationDetailScreen(
                            stationId = station.id,
                            station = station,
                            onBack = {
                                navigationRoute = null
                                selectedStation = null
                            },
                            onNavigate = { route ->
                                when (route) {
                                    "qrScanner" -> {
                                        showQRScanner = true
                                    }
                                    else -> {
                                        navigationRoute = route
                                    }
                                }
                            }
                        )
                    }
                }
                else -> {
                    when (currentTab) {
                        BottomNavItem.Home -> {
                            HomeScreen(
                                onNavigate = { route, station ->
                                    when (route) {
                                        "stationDetail" -> {
                                            if (station != null) {
                                                selectedStation = station
                                                navigationRoute = route
                                            }
                                        }
                                        "qrScanner" -> {
                                            showQRScanner = true
                                        }
                                        "notifications" -> {
                                            // TODO: 通知功能暂未实现，暂不导航
                                            // 后续可以在这里添加通知页面的导航逻辑
                                        }
                                        else -> {
                                            // 其他未知路由暂不处理，避免导航栏消失
                                        }
                                    }
                                }
                            )
                        }
                        BottomNavItem.Explore -> {
                            ExploreScreen(
                                onNavigate = { action ->
                                    when (action) {
                                        "package" -> {
                                            currentTab = BottomNavItem.Mine
                                            mineRoute = "package"
                                        }
                                    }
                                },
                                userId = userId
                            )
                        }
                        BottomNavItem.Order -> {
                            OrdersTabScreen(
                                userId = userId,
                                onNavigateHome = { currentTab = BottomNavItem.Home }
                            )
                        }
                        BottomNavItem.Mine -> {
                            if (mineRoute == null) {
                                MineScreen(
                                    onNavigate = { action ->
                                        mineRoute = action
                                    }
                                )
                            } else {
                                when (mineRoute) {
                                    "package" -> PackageScreen(
                                        onBack = { mineRoute = null },
                                        userId = userId
                                    )
                                    "orders" -> OrdersScreen(
                                        onBack = { mineRoute = null },
                                        userId = userId
                                    )
                                    "faultReport" -> FaultReportScreen(
                                        onBack = { mineRoute = null },
                                        userId = userId
                                    )
                                    "settings" -> SettingsScreen { mineRoute = null }
                                    "about" -> AboutScreen { mineRoute = null }
                                    "helpCenter" -> HelpCenterScreen { mineRoute = null }
                                    "editProfile" -> EditProfileScreen(
                                        onBack = { mineRoute = null }
                                    )
                                    else -> Text(text = "敬请期待", color = Color.Gray)
                                }
                            }
                        }
                        else -> {
                            // 其他页面暂未实现
                            Text(text = "敬请期待", color = Color.Gray)
                        }
                    }
                }
            }
        }
        
        // 支付弹窗
        pendingPaymentOrder?.let { order ->
            PaymentDialog(
                order = order,
                onPay = {
                    rechargeViewModel.payOrder(userId, order.orderId)
                    rechargeViewModel.loadUserOrders(userId)
                },
                onDismiss = {
                    // 支付弹窗关闭时不清除订单，让用户可以再次打开
                }
            )
        }
        
        // 错误弹窗（充电相关）
        errorMessage?.let { error ->
            ErrorDialog(
                message = error,
                onDismiss = {
                    rechargeViewModel.clearError()
                }
            )
        }
        
        // 错误弹窗（换电相关）
        swapErrorMessage?.let { error ->
            ErrorDialog(
                message = error,
                onDismiss = {
                    batterySwapViewModel.clearError()
                }
            )
        }
        
        // 开始充电确认对话框
        if (showStartRechargeDialog && scannedDeviceCode != null) {
            AlertDialog(
                onDismissRequest = {
                    showStartRechargeDialog = false
                    scannedDeviceCode = null
                },
                title = {
                    Text("确认开始充电", fontWeight = FontWeight.Bold)
                },
                text = {
                    Column {
                        Text("是否开始充电？")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "设备编号：$scannedDeviceCode",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scannedDeviceCode?.let { deviceCode ->
                                showStartRechargeDialog = false
                                // 开始充电
                                rechargeViewModel.startRecharge(userId, deviceCode)
                                // 开始充电后重新加载订单
                                rechargeViewModel.loadUserOrders(userId)
                                scannedDeviceCode = null
                            }
                        },
                        enabled = startRechargeState !is StartRechargeState.Loading
                    ) {
                        if (startRechargeState is StartRechargeState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("确认开始")
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showStartRechargeDialog = false
                            scannedDeviceCode = null
                        }
                    ) {
                        Text("取消")
                    }
                }
            )
        }
        
        // 柜门打开弹窗
        if (showDoorOpenDialog && selectedSlotId != null) {
            DoorOpenDialog(
                slotId = (selectedSlotNumber ?: selectedSlotId!!.toInt()).toLong(), // 使用slotNumber，如果没有则使用slotId，并转换为Long
                isReturn = isReturnOperation,
                onConfirm = {
                    showDoorOpenDialog = false
                    if (isReturnOperation && swapOrder != null) {
                        // 显示换电订单详情
                        showSwapOrderDetail = true
                    }
                },
                onDismiss = {
                    showDoorOpenDialog = false
                }
            )
        }
        
        // 监听换电订单状态变化
        LaunchedEffect(swapOrder) {
            if (swapOrder != null && selectedSlotId != null) {
                // 判断是取电池还是还电池
                isReturnOperation = swapOrder!!.orderStatus == com.example.chargelinkapp.data.model.SwapOrderStatus.COMPLETED
                showDoorOpenDialog = true
            }
        }
    }
}

@Composable
fun CustomBottomNavigationBar(
    currentTab: BottomNavItem,
    onTabSelected: (BottomNavItem) -> Unit
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Explore,
        BottomNavItem.Power,
        BottomNavItem.Order,
        BottomNavItem.Mine
    )
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp)  // 增加垂直内边距，让按钮上移
                // 减小整体高度，让导航栏更紧凑
                .height(70.dp),  // 从80dp减小到70dp
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically  // 从Bottom改为CenterVertically，让按钮上移
        ) {
            // 左侧按钮：首页、探索
            BottomNavButton(
                item = BottomNavItem.Home,
                isSelected = currentTab == BottomNavItem.Home,
                onClick = { onTabSelected(BottomNavItem.Home) }
            )
            BottomNavButton(
                item = BottomNavItem.Explore,
                isSelected = currentTab == BottomNavItem.Explore,
                onClick = { onTabSelected(BottomNavItem.Explore) }
            )
            
            // 中间特殊按钮：用电
            Box(
                modifier = Modifier
                    .weight(1f)
                    // 增加高度，确保文字不被遮挡
                    .height(70.dp),  // 从65dp增加到70dp
                contentAlignment = Alignment.Center  // 保持居中对齐
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelected(BottomNavItem.Power) }
                        .padding(vertical = 4.dp),  // 添加垂直内边距，确保文字不被遮挡
                    verticalArrangement = Arrangement.Top  // 保持文字在顶部
                ) {
                    // 大尺寸圆形按钮，带渐变背景和阴影，向上凸起
                    Box(
                        modifier = Modifier
                            // 减小上移距离，让整体更紧凑
                            .offset(y = 0.dp)  // 从(-4)dp改为0dp，让按钮不再上移
                            .size(36.dp)  // 从40dp减小到36dp，给文字留出更多空间
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF1E90FF), // #1E90FF
                                        Color(0xFF1873CC)  // #1873CC
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = BottomNavItem.Power.icon),
                            contentDescription = BottomNavItem.Power.title,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)  // 从20dp减小到18dp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))  // 增加间距，确保文字不被遮挡
                    Text(
                        text = BottomNavItem.Power.title,
                        color = Color(0xFF1E90FF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            // 右侧按钮：订单、我的
            BottomNavButton(
                item = BottomNavItem.Order,
                isSelected = currentTab == BottomNavItem.Order,
                onClick = { onTabSelected(BottomNavItem.Order) }
            )
            BottomNavButton(
                item = BottomNavItem.Mine,
                isSelected = currentTab == BottomNavItem.Mine,
                onClick = { onTabSelected(BottomNavItem.Mine) }
            )
        }
    }
}

@Composable
fun RowScope.BottomNavButton(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
            modifier = Modifier
                .weight(1f)
                // 增加高度，确保文字不被遮挡
                .height(56.dp)  // 从48dp增加到56dp，给文字留出足够空间
                .padding(horizontal = 2.dp, vertical = 2.dp),  // 调整垂直内边距
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top  // 保持文字在顶部
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(32.dp)  // 从38dp减小到32dp，给文字留出更多空间
        ) {
            Icon(
                painter = painterResource(id = item.icon),
                contentDescription = item.title,
                tint = if (isSelected) Color(0xFF1E90FF) else Color(0xFF9CA3AF),
                modifier = Modifier.size(18.dp)  // 从20dp减小到18dp
            )
        }
        Spacer(modifier = Modifier.height(2.dp))  // 添加小间距，确保文字不被遮挡
        Text(
            text = item.title,
            color = if (isSelected) Color(0xFF1E90FF) else Color(0xFF9CA3AF),
            fontSize = 12.sp
        )
    }
}
