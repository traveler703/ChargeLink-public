package com.example.chargelinkapp.ui.orders

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.chargelinkapp.data.local.UserSessionManager
import com.example.chargelinkapp.ui.viewmodel.FeedbackViewModel
import com.example.chargelinkapp.ui.viewmodel.SubmitState
import com.example.chargelinkapp.ui.viewmodel.OrderViewModel
import com.example.chargelinkapp.ui.viewmodel.EndOrderState
import com.example.chargelinkapp.ui.viewmodel.PayOrderState
import com.example.chargelinkapp.ui.viewmodel.ReturnBatteryState
import com.example.chargelinkapp.ui.recharge.QRScannerScreen
import com.example.chargelinkapp.data.model.BatterySlotInfo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import dagger.hilt.android.AndroidEntryPoint

private val DetailBackground = Color(0xFFF5F7FB)

data class OrderDetailUi(
    val orderNo: String,
    val status: OrderStatus,
    val serviceType: OrderType,
    val createdTime: String,
    val completedTime: String,
    val stationName: String,
    val stationAddress: String,
    val deviceNo: String,
    val duration: String,
    val consumption: String,
    val unitPrice: String,
    val totalAmount: Double,
    val paymentMethod: String? = null,
    val paymentTime: String? = null,
    val transactionNo: String,
    val rawOrderId: Long? = null, // 用于结束订单API调用
    // 计费策略信息（充电订单专用）
    val policyName: String? = null,
    val basePrice: Double? = null,
    val peakPrice: Double? = null,
    // 电池ID（换电订单专用）
    val batteryId: Long? = null
)

@Composable
fun OrderDetailScreen(
    order: OrderDetailUi,
    onBack: () -> Unit,
    userId: Long = 8L, // 默认用户ID，实际应从UserSessionManager获取
    feedbackViewModel: FeedbackViewModel = hiltViewModel(),
    orderViewModel: OrderViewModel = hiltViewModel()
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val submitState by feedbackViewModel.submitState.collectAsState()
    val orderFeedbackStatus by feedbackViewModel.orderFeedbackStatus.collectAsState()
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var userPhone by remember { mutableStateOf<String?>(null) }
    
    // 扫描相关状态
    var showQRScanner by remember { mutableStateOf(false) }
    val returnBatteryState by orderViewModel.returnBatteryState.collectAsState()
    val availableSlots by orderViewModel.availableSlots.collectAsState()
    val cabinetInfo by orderViewModel.cabinetInfo.collectAsState()
    val stationInfo by orderViewModel.stationInfo.collectAsState()
    var showReturnConfirmDialog by remember { mutableStateOf(false) }
    var selectedSlot by remember { mutableStateOf<BatterySlotInfo?>(null) }

    // 生成订单唯一标识
    val orderKey = remember(order.orderNo) { "order_${order.orderNo}" }

    // 获取用户手机号 - 使用UserSessionManager获取真实手机号
    LaunchedEffect(Unit) {
        val userSessionManager = UserSessionManager(context)
        try {
            val phone = userSessionManager.getPhoneNumber()
            userPhone = phone ?: ""
        } catch (e: Exception) {
            userPhone = ""
        }
    }

    // 实时检查订单是否已有反馈 - 页面加载时、订单号变化时、以及定期检查
    LaunchedEffect(order.orderNo) {
        // 立即检查一次
        feedbackViewModel.checkOrderFeedbackByOrderNo(
            orderNo = order.orderNo,
            orderKey = orderKey
        )
        
        // 定期检查反馈状态（每5秒检查一次，确保实时性）
        while (true) {
            kotlinx.coroutines.delay(5000) // 5秒间隔
            feedbackViewModel.checkOrderFeedbackByOrderNo(
                orderNo = order.orderNo,
                orderKey = orderKey
            )
        }
    }

    // 监听提交状态，成功时关闭对话框并刷新反馈状态
    LaunchedEffect(submitState) {
        when (val state = submitState) {
            is SubmitState.Success -> {
                Toast.makeText(context, "反馈已成功提交", Toast.LENGTH_SHORT).show()
                showFeedbackDialog = false
                // 立即刷新反馈状态，确保按钮状态正确更新
                feedbackViewModel.checkOrderFeedbackByOrderNo(
                    orderNo = order.orderNo,
                    orderKey = orderKey
                )
                feedbackViewModel.resetSubmitState()
            }
            is SubmitState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                feedbackViewModel.resetSubmitState()
            }
            else -> {}
        }
    }

    // 检查订单是否已有反馈
    val hasFeedback = orderFeedbackStatus[orderKey] ?: false
    
    // 监听结束订单状态
    val endOrderState by orderViewModel.endOrderState.collectAsState()
    
    // 结束订单成功后刷新并返回
    LaunchedEffect(endOrderState) {
        when (val state = endOrderState) {
            is EndOrderState.Success -> {
                Toast.makeText(context, "订单已成功结束", Toast.LENGTH_SHORT).show()
                // 刷新订单列表
                orderViewModel.refreshOrders(userId)
                orderViewModel.resetEndOrderState()
                onBack()
            }
            is EndOrderState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                orderViewModel.resetEndOrderState()
            }
            else -> {}
        }
    }
    
    // 监听归还电池状态
    LaunchedEffect(returnBatteryState) {
        when (val state = returnBatteryState) {
            is ReturnBatteryState.SlotsReady -> {
                // 有空闲槽位，显示确认对话框
                if (state.slots.isNotEmpty()) {
                    selectedSlot = state.slots.first() // 使用第一个空闲槽位
                    showReturnConfirmDialog = true
                } else {
                    // 理论上不应该发生，但作为防御性编程
                    Toast.makeText(context, "未找到可用的空闲槽位", Toast.LENGTH_SHORT).show()
                    showQRScanner = false
                    orderViewModel.resetReturnBatteryState()
                }
            }
            is ReturnBatteryState.NoAvailableSlot -> {
                // 没有空闲槽位，显示提示信息
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                showQRScanner = false
                orderViewModel.resetReturnBatteryState()
            }
            is ReturnBatteryState.Success -> {
                Toast.makeText(context, "电池归还成功，订单已完成", Toast.LENGTH_SHORT).show()
                showQRScanner = false
                showReturnConfirmDialog = false
                orderViewModel.resetReturnBatteryState()
                // 刷新订单列表
                orderViewModel.refreshOrders(userId)
                onBack()
            }
            is ReturnBatteryState.Error -> {
                // 错误情况，显示错误信息
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                showReturnConfirmDialog = false
                // 如果是获取槽位信息失败，关闭扫描界面
                if (returnBatteryState is ReturnBatteryState.Error) {
                    showQRScanner = false
                }
                orderViewModel.resetReturnBatteryState()
            }
            else -> {}
        }
    }
    
    // 监听支付订单状态
    val payOrderState by orderViewModel.payOrderState.collectAsState()
    
    // 支付成功后打开支付宝URL
    LaunchedEffect(payOrderState) {
        when (val state = payOrderState) {
            is PayOrderState.Success -> {
                // 打开支付宝H5支付链接
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(state.payUrl))
                    context.startActivity(intent)
                    Toast.makeText(context, "正在跳转支付宝支付...", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "打开支付页面失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }
                orderViewModel.resetPayOrderState()
            }
            is PayOrderState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                orderViewModel.resetPayOrderState()
            }
            else -> {}
        }
    }

    // 添加调试日志
    LaunchedEffect(orderFeedbackStatus) {
        val statusMap: Map<String, Boolean> = orderFeedbackStatus
        println("OrderDetail: orderKey=$orderKey, hasFeedback=$hasFeedback")
        println("OrderDetail: all statuses=${statusMap.keys.map { key -> "$key:${statusMap[key]}" }}")
    }
    
    val handleCopy: (String, String) -> Unit = { label, value ->
        clipboardManager.setText(AnnotatedString(value))
        Toast.makeText(context, "${label}已复制", Toast.LENGTH_SHORT).show()
    }
    

    Scaffold(
        topBar = {
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                    Text(
                        text = "订单详情",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DetailBackground)
                .padding(paddingValues)
        ) {
            StatusBanner(order)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    InfoCard(title = "订单信息") {
                        InfoRow("订单编号", order.orderNo, copyable = true, onCopy = handleCopy)
                        InfoRow("服务类型", order.serviceType.label)
                        InfoRow("创建时间", order.createdTime)
                        // 进行中的订单不显示完成时间
                        if (order.status != OrderStatus.InProgress) {
                            InfoRow("完成时间", order.completedTime)
                        }
                    }
                }
                item {
                    InfoCard(title = "站点信息") {
                        InfoRow("站点名称", order.stationName)
                        InfoRow("站点地址", order.stationAddress)
                        InfoRow("设备编号", order.deviceNo, copyable = true, onCopy = handleCopy)
                    }
                }
                item {
                    InfoCard(title = "消费详情") {
                        InfoRow("服务时长", order.duration)
                        // 只有充电订单显示消耗电量
                        if (order.serviceType == OrderType.Charging) {
                            InfoRow("消耗电量", order.consumption)
                        }
                        // 充电订单显示计费策略信息，换电订单不显示单价
                        if (order.serviceType == OrderType.Charging && order.policyName != null) {
                            InfoRow("计费", order.policyName)
                            if (order.basePrice != null) {
                                InfoRow("基础计费", String.format("%.2f 元/kWh", order.basePrice))
                            }
                            if (order.peakPrice != null) {
                                InfoRow("高峰期计费", String.format("%.2f 元/kWh", order.peakPrice))
                            }
                        }
                        // 换电订单不显示单价
                        DividerRow()
                        TotalRow(order.totalAmount)
                    }
                }
                item {
                    InfoCard(title = "支付信息") {
                        // 只有当支付方式存在时才显示支付方式和支付时间
                        if (order.paymentMethod != null) {
                            InfoRow("支付方式", order.paymentMethod)
                            if (order.paymentTime != null) {
                                InfoRow("支付时间", order.paymentTime)
                            }
                        }
                        InfoRow("支付流水号", order.transactionNo, copyable = true, onCopy = handleCopy)
                    }
                }
                // 底部操作按钮 - 可随内容滚动
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color.White,
                        shadowElevation = 4.dp,
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // 根据订单状态显示不同按钮
                            when (order.status) {
                                OrderStatus.InProgress -> {
                                    // 进行中订单显示"结束订单"按钮
                                    // 换电订单需要扫描换电柜二维码，充电订单直接结束
                                    Button(
                                        onClick = {
                                            if (order.serviceType == OrderType.Swap) {
                                                // 换电订单：显示扫描界面
                                                if (order.batteryId == null) {
                                                    Toast.makeText(context, "无法归还电池：电池ID缺失", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    showQRScanner = true
                                                }
                                            } else {
                                                // 充电订单：直接结束
                                                order.rawOrderId?.let { orderId ->
                                                    orderViewModel.endOrder(orderId)
                                                } ?: run {
                                                    Toast.makeText(context, "无法结束订单：订单ID缺失", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                        enabled = endOrderState !is EndOrderState.Loading && 
                                                 returnBatteryState !is ReturnBatteryState.Returning &&
                                                 returnBatteryState !is ReturnBatteryState.LoadingSlots,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFEF4444) // 红色表示结束
                                        )
                                    ) {
                                        if (endOrderState is EndOrderState.Loading || 
                                            returnBatteryState is ReturnBatteryState.Returning ||
                                            returnBatteryState is ReturnBatteryState.LoadingSlots) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = Color.White,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text("结束订单")
                                        }
                                    }
                                }
                                OrderStatus.PendingPayment -> {
                                    // 待支付订单显示"去支付"按钮
                                    Button(
                                        onClick = {
                                            order.rawOrderId?.let { orderId ->
                                                orderViewModel.payOrder(userId, orderId)
                                            } ?: run {
                                                Toast.makeText(context, "无法支付：订单ID缺失", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        enabled = payOrderState !is PayOrderState.Loading,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFFA500) // 橙色表示支付
                                        )
                                    ) {
                                        if (payOrderState is PayOrderState.Loading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = Color.White,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text("去支付")
                                        }
                                    }
                                }
                                else -> {
                                    // 已完成/已取消订单显示"投诉反馈"按钮
                                    // 如果已有反馈，按钮禁用并显示"已反馈"
                                    Button(
                                        onClick = {
                                            if (!hasFeedback) {
                                                showFeedbackDialog = true
                                            }
                                        },
                                        enabled = !hasFeedback && submitState !is SubmitState.Loading,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = if (hasFeedback) {
                                            ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF9CA3AF),
                                                contentColor = Color.White
                                            )
                                        } else {
                                            ButtonDefaults.buttonColors()
                                        }
                                    ) {
                                        Text(if (hasFeedback) "已反馈" else "投诉反馈")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    // 扫描二维码界面（仅换电订单）
    if (showQRScanner && order.serviceType == OrderType.Swap) {
        QRScannerScreen(
            onScanResult = { deviceCode ->
                showQRScanner = false
                // 只接受换电柜二维码（SC开头）
                if (deviceCode.startsWith("SC")) {
                    val cabinetId = orderViewModel.extractCabinetId(deviceCode)
                    if (cabinetId != null) {
                        // 检查槽位信息
                        orderViewModel.checkCabinetSlots(cabinetId)
                    } else {
                        Toast.makeText(context, "无效的换电柜二维码格式", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "请扫描换电柜二维码（SC开头）", Toast.LENGTH_SHORT).show()
                }
            },
            onBack = {
                showQRScanner = false
                orderViewModel.resetReturnBatteryState()
            }
        )
    }
    
    // 确认归还对话框
    if (showReturnConfirmDialog && selectedSlot != null && order.batteryId != null) {
        AlertDialog(
            onDismissRequest = {
                showReturnConfirmDialog = false
                orderViewModel.resetReturnBatteryState()
            },
            title = {
                Text("确认归还电池", fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    // 显示站点和换电柜信息
                    val stationName = stationInfo?.stationName ?: order.stationName ?: "未知站点"
                    val cabinetName = cabinetInfo?.deviceName ?: "换电柜"
                    Text("站点：$stationName")
                    Text("换电柜：$cabinetName")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("是否将电池归还到槽位 ${selectedSlot!!.slotNumber}？")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("归还后订单将自动完成", fontSize = 14.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        orderViewModel.returnBatteryToSlot(
                            userId = userId,
                            slotId = selectedSlot!!.slotId,
                            batteryId = order.batteryId!!
                        )
                    },
                    enabled = returnBatteryState !is ReturnBatteryState.Returning
                ) {
                    if (returnBatteryState is ReturnBatteryState.Returning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("确认归还")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showReturnConfirmDialog = false
                        orderViewModel.resetReturnBatteryState()
                    }
                ) {
                    Text("取消")
                }
            }
        )
    }
    
    // 反馈对话框
    if (showFeedbackDialog) {
        OrderFeedbackDialog(
            order = order,
            userId = userId,
            onDismiss = { showFeedbackDialog = false },
            onSubmit = { feedbackType, description, contactInfo, imageUrls ->
                feedbackViewModel.submitFeedback(
                    userId = userId,
                    feedbackType = feedbackType,
                    title = "订单反馈 - ${order.orderNo}",
                    description = description,
                    contactInfo = contactInfo,
                    imageUrls = imageUrls,
                    stationHint = "${order.stationName} - ${order.stationAddress}",
                    orderNo = order.orderNo
                )
                // 注意：不在这里关闭对话框，而是在监听到submitState为Success时关闭
            },
            submitState = submitState,
            defaultContactInfo = userPhone
        )
    }
}

@Composable
private fun StatusBanner(order: OrderDetailUi) {
    val (color, label) = when (order.status) {
        OrderStatus.Completed -> Color(0xFF32CD32) to "已完成"
        OrderStatus.InProgress -> Color(0xFFFFA500) to "进行中"
        OrderStatus.PendingPayment -> Color(0xFFFFA500) to "待支付"
        OrderStatus.Cancelled -> Color(0xFF9CA3AF) to "已取消"
    }
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                color = color,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
            content()
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    copyable: Boolean = false,
    onCopy: ((String, String) -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color(0xFF94A3B8), fontSize = 13.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.widthIn(max = 220.dp)
        ) {
            Text(
                text = value,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (copyable) {
                IconButton(
                    onClick = { onCopy?.invoke(label, value) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "复制 $label",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DividerRow() {
    Box(
        modifier = Modifier
            .padding(vertical = 10.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFFF1F5F9))
    )
}

@Composable
private fun TotalRow(amount: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("总计", fontWeight = FontWeight.Medium)
        Text(
            text = "¥ ${"%.2f".format(amount)}",
            color = Color(0xFF1E90FF),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

