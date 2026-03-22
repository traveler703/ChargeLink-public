package com.example.chargelinkapp.ui.recharge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Battery0Bar
import androidx.compose.material.icons.filled.BatteryFull
import com.example.chargelinkapp.ui.recharge.OrderInfoRow
import com.example.chargelinkapp.ui.recharge.formatDateTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.chargelinkapp.ui.viewmodel.BatterySwapViewModel
import com.example.chargelinkapp.ui.viewmodel.TakeBatteryState

/**
 * 换电选择界面（取电池/还电池）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatterySwapScreen(
    cabinetId: Long,
    userId: Long,
    onBack: () -> Unit,
    onTakeBattery: () -> Unit,
    onReturnBattery: () -> Unit,
    viewModel: BatterySwapViewModel = viewModel()
) {
    var showReturnDialog by remember { mutableStateOf(false) }
    var showTakeBatteryDialog by remember { mutableStateOf(false) }
    var currentBatteryId by remember { mutableStateOf<Long?>(null) }
    val takeBatteryState by viewModel.takeBatteryState.collectAsState()
    
    // 获取用户当前使用的电池ID
    LaunchedEffect(Unit) {
        viewModel.getCurrentBatteryId(userId) { batteryId ->
            currentBatteryId = batteryId
        }
    }
    
    // 监听取电池状态
    LaunchedEffect(takeBatteryState) {
        when (val state = takeBatteryState) {
            is TakeBatteryState.Ready -> {
                // 有可用电池，显示确认对话框
                showTakeBatteryDialog = true
            }
            is TakeBatteryState.Success -> {
                // 取电池成功，关闭对话框
                showTakeBatteryDialog = false
                viewModel.resetTakeBatteryState()
                onTakeBattery()
            }
            is TakeBatteryState.NoBattery -> {
                // 没有可用电池，显示错误
                showTakeBatteryDialog = false
                viewModel.setError(state.message)
                viewModel.resetTakeBatteryState()
            }
            is TakeBatteryState.Error -> {
                // 错误，显示错误信息
                showTakeBatteryDialog = false
                viewModel.setError(state.message)
                viewModel.resetTakeBatteryState()
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("换电服务") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF6F7FB))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // 换电图标
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Color(0xFF1E90FF).copy(alpha = 0.1f),
                        RoundedCornerShape(60.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.BatteryFull,
                    contentDescription = null,
                    tint = Color(0xFF1E90FF),
                    modifier = Modifier.size(64.dp)
                )
            }
            
            Text(
                text = "请选择操作",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // 取电池按钮
            Button(
                onClick = {
                    // 先检查可用电池
                    viewModel.checkAvailableBatteries(cabinetId)
                },
                enabled = takeBatteryState !is TakeBatteryState.Checking && 
                         takeBatteryState !is TakeBatteryState.Taking,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E90FF)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BatteryFull,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "取电池",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
            
            // 还电池按钮
            Button(
                onClick = {
                    if (currentBatteryId != null) {
                        showReturnDialog = true
                    } else {
                        // 如果没有当前使用的电池，需要先获取
                        viewModel.getCurrentBatteryId(userId) { batteryId ->
                            if (batteryId != null) {
                                currentBatteryId = batteryId
                                showReturnDialog = true
                            } else {
                                viewModel.setError("您当前没有正在使用的电池")
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF10B981)
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = currentBatteryId != null
            ) {
                Icon(
                    imageVector = Icons.Default.Battery0Bar,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "还电池",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
            
            if (currentBatteryId == null) {
                Text(
                    text = "您当前没有正在使用的电池",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
            }
        }
    }
    
    // 取电池确认对话框
    if (showTakeBatteryDialog && takeBatteryState is TakeBatteryState.Ready) {
        val selectedSlot = (takeBatteryState as TakeBatteryState.Ready).slot
        AlertDialog(
            onDismissRequest = {
                showTakeBatteryDialog = false
                viewModel.resetTakeBatteryState()
            },
            title = {
                Text("确认取电池", fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("是否从槽位 ${selectedSlot.slotNumber} 取出电池？")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "取出后订单将自动创建",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.takeBattery(userId, selectedSlot.slotId)
                    },
                    enabled = takeBatteryState !is TakeBatteryState.Taking
                ) {
                    if (takeBatteryState is TakeBatteryState.Taking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("确认取出")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showTakeBatteryDialog = false
                        viewModel.resetTakeBatteryState()
                    }
                ) {
                    Text("取消")
                }
            }
        )
    }
    
    // 还电池确认对话框
    if (showReturnDialog && currentBatteryId != null) {
        AlertDialog(
            onDismissRequest = { showReturnDialog = false },
            title = { Text("确认还电池") },
            text = { Text("确定要归还当前使用的电池吗？") },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentBatteryId != null) {
                            viewModel.returnBattery(userId, cabinetId, currentBatteryId!!)
                            showReturnDialog = false
                            onReturnBattery()
                        }
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReturnDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

/**
 * 柜门打开提示弹窗
 */
@Composable
fun DoorOpenDialog(
    slotId: Long,
    isReturn: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isReturn) "请放回电池" else "请取走电池",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${slotId}号柜门已打开",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1E90FF)
                )
                Text(
                    text = if (isReturn) "请将电池放入打开的柜门中" else "请从打开的柜门中取走电池",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
            }
        },
        confirmButton = {
            if (isReturn) {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E90FF)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "已放回",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            } else {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E90FF)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "确定",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * 换电订单信息界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwapOrderDetailScreen(
    order: com.example.chargelinkapp.data.model.SwapOrder,
    onBack: () -> Unit,
    onReturnBattery: () -> Unit = {} // 还电池回调
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("换电订单详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            // 如果订单状态是"使用中"，显示"还电池"按钮
            if (order.orderStatus == com.example.chargelinkapp.data.model.SwapOrderStatus.CHARGING) {
                Surface(color = Color.White, shadowElevation = 4.dp) {
                    Button(
                        onClick = onReturnBattery,
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Battery0Bar,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "还电池",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF6F7FB))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // 订单信息卡片
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OrderInfoRow("订单编号", order.orderId.toString())
                    OrderInfoRow("电池编号", order.batteryId.toString())
                    OrderInfoRow("开始时间", formatDateTime(order.startTime))
                    order.endTime?.let {
                        OrderInfoRow("结束时间", formatDateTime(it))
                    }
                    OrderInfoRow("订单状态", if (order.orderStatus == com.example.chargelinkapp.data.model.SwapOrderStatus.COMPLETED) "已完成" else "使用中")
                }
            }
        }
    }
}

