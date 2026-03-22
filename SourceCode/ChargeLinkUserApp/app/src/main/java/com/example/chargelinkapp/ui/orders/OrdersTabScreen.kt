package com.example.chargelinkapp.ui.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.chargelinkapp.data.model.Order
import com.example.chargelinkapp.ui.viewmodel.OrderViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Composable
fun OrdersTabScreen(
    showTopBar: Boolean = false,
    onBack: (() -> Unit)? = null,
    onNavigateHome: () -> Unit = {},
    userId: Long = 8L, // 默认用户ID，实际应从UserSessionManager获取
    orderViewModel: OrderViewModel = hiltViewModel()
) {
    var orderStatusFilter by remember { mutableStateOf(OrderStatusFilter.All) }
    var typeFilter by remember { mutableStateOf(OrderType.All) }
    var selectedOrder by remember { mutableStateOf<OrderDetailUi?>(null) }
    var isLoadingDetail by remember { mutableStateOf(false) }

    val uiState by orderViewModel.uiState.collectAsState()

    // 将筛选条件映射到API参数
    val orderStatusApiParam = when (orderStatusFilter) {
        OrderStatusFilter.All -> null
        OrderStatusFilter.Charging -> "charging" // 充电中
        OrderStatusFilter.PendingPayment -> "pending_payment" // 待支付
        OrderStatusFilter.Completed -> "completed" // 已完成
    }
    
    val serviceTypeFilter = when (typeFilter) {
        OrderType.All -> null
        OrderType.Charging -> "recharge"
        OrderType.Swap -> "swap"
    }

    // 当筛选条件改变时，重新加载订单
    LaunchedEffect(orderStatusFilter, typeFilter) {
        orderViewModel.loadOrders(userId, orderStatusApiParam, serviceTypeFilter)
    }

    // 初始加载
    LaunchedEffect(Unit) {
        orderViewModel.loadOrders(userId, orderStatusApiParam, serviceTypeFilter)
    }

    if (selectedOrder != null) {
        OrderDetailScreen(
            order = selectedOrder!!,
            onBack = { selectedOrder = null },
            userId = userId
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F7FB))
    ) {
        Column(
            modifier = Modifier
                .background(Color.White)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            if (showTopBar) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onBack?.invoke() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                    Text(text = "返回", color = Color(0xFF1E90FF))
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "我的订单", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = {
                        orderViewModel.refreshOrders(userId, orderStatusApiParam, serviceTypeFilter)
                    },
                    enabled = !uiState.isLoading
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "刷新",
                        tint = if (uiState.isLoading) Color.Gray else Color(0xFF1E90FF)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownFilter(
                    modifier = Modifier.weight(1f),
                    label = "订单状态",
                    value = orderStatusFilter.label,
                    options = OrderStatusFilter.entries,
                    onSelected = { orderStatusFilter = it }
                )
                DropdownFilter(
                    modifier = Modifier.weight(1f),
                    label = "服务类型",
                    value = typeFilter.label,
                    options = OrderType.entries,
                    onSelected = { typeFilter = it }
                )
            }
        }

        // 显示加载状态
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.error != null) {
            // 显示错误状态
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "加载失败",
                        color = Color(0xFF9CA3AF),
                        fontSize = 16.sp
                    )
                    Text(
                        text = uiState.error ?: "未知错误",
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp
                    )
                }
            }
        } else if (uiState.orders.isEmpty()) {
            EmptyState(onNavigateHome = onNavigateHome)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.orders, key = { it.orderId }) { order ->
                    OrderCard(
                        order = order.toOrderMock(), 
                        onDetail = { 
                            // 点击订单卡片时，先加载完整详情数据
                            isLoadingDetail = true
                            orderViewModel.loadOrderDetail(order.orderId)
                            // 由于轻量级数据可能缺少详情信息，先使用现有数据打开详情页
                            // 如果需要完整数据，可以在 OrderDetailScreen 中再次加载
                            selectedOrder = order.toOrderDetailUi()
                            isLoadingDetail = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun <T : FilterOption> DropdownFilter(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    options: List<T>,
    onSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(text = label, color = Color(0xFF94A3B8), fontSize = 12.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Box {
            Surface(
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                color = Color(0xFFF9FAFB),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = value, modifier = Modifier.weight(1f))
                    Text(text = "▼", color = Color(0xFF94A3B8))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: OrderMock, onDetail: (OrderDetailUi) -> Unit) {
    val statusColor = when (order.status) {
        OrderStatus.Completed -> Color(0xFF32CD32)
        OrderStatus.InProgress -> Color(0xFFFFA500)
        OrderStatus.PendingPayment -> Color(0xFFFFA500)
        OrderStatus.Cancelled -> Color(0xFF9CA3AF)
    }
    val typeColor = if (order.type == OrderType.Charging) Color(0xFF1E90FF) else Color(0xFF32CD32)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        onClick = { onDetail(order.toDetailUi()) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.maskedId,
                    color = Color(0xFF6B7280),
                    fontSize = 13.sp
                )
                Surface(
                    color = statusColor,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = order.status.label,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Top) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = typeColor.copy(alpha = 0.12f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (order.type == OrderType.Charging) "⚡" else "🔋",
                            fontSize = 20.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = order.type.label, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(
                                1.dp,
                                if (order.paid) Color(0xFF32CD32) else Color(0xFFFFA500)
                            ),
                            color = Color.Transparent
                        ) {
                            Text(
                                text = if (order.paid) "已付费" else "未付费",
                                color = if (order.paid) Color(0xFF32CD32) else Color(0xFFFFA500),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${order.stationName} · ${order.address}",
                        color = Color(0xFF6B7280),
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${order.startTime} - ${order.endTime}",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¥ ${"%.2f".format(order.amount)}",
                    color = Color(0xFF1E90FF),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onDetail(order.toDetailUi()) }
                ) {
                    Text(text = "查看详情", color = Color(0xFF1E90FF), fontSize = 14.sp)
                }
            }
        }
    }
}

private fun OrderMock.toDetailUi(): OrderDetailUi {
    val serviceLabel = if (type == OrderType.Charging) "充电" else "换电"
    return OrderDetailUi(
        orderNo = id,
        status = status,
        serviceType = type,
        createdTime = startTime,
        completedTime = endTime,
        stationName = stationName,
        stationAddress = address,
        deviceNo = "CZ-${id.takeLast(3)}",
        duration = "1小时25分钟",
        consumption = if (type == OrderType.Charging) "2.5 kWh" else "—",
        unitPrice = if (type == OrderType.Charging) "1.20 元/kWh" else "5 元/次",
        totalAmount = amount,
        paymentMethod = "支付宝",
        paymentTime = endTime,
        transactionNo = "${serviceLabel}-${id}"
    )
}

@Composable
private fun EmptyState(onNavigateHome: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(140.dp),
            shape = CircleShape,
            color = Color(0xFFE5E7EB)
        ) {}
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "您还没有任何订单哦~", color = Color(0xFF9CA3AF))
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onNavigateHome() },
            color = Color.Transparent,
            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
        ) {
            Box(
                modifier = Modifier.padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "去首页看看", color = Color(0xFF1E90FF))
            }
        }
    }
}

interface FilterOption {
    val label: String
}

enum class OrderStatusFilter(override val label: String) : FilterOption {
    All("全部状态"),
    Charging("充电中"),
    PendingPayment("待支付"),
    Completed("已完成")
}

enum class OrderType(override val label: String) : FilterOption {
    All("全部类型"),
    Charging("充电"),
    Swap("换电")
}

enum class OrderStatus(val label: String) {
    Completed("已完成"),
    InProgress("进行中"),
    PendingPayment("待支付"),
    Cancelled("已取消")
}

data class OrderMock(
    val id: String,
    val type: OrderType,
    val paid: Boolean,
    val stationName: String,
    val address: String,
    val startTime: String,
    val endTime: String,
    val amount: Double,
    val status: OrderStatus
) {
    val maskedId: String
        get() = if (id.length >= 12) {
            "${id.substring(0, 8)}...${id.takeLast(4)}"
        } else {
            id
        }
}

/**
 * 将API返回的Order转换为OrderMock
 */
private fun Order.toOrderMock(): OrderMock {
    val orderType = when (serviceType) {
        "recharge" -> OrderType.Charging
        "swap" -> OrderType.Swap
        else -> OrderType.Charging
    }
    
    val statusEnum = when (this.orderStatus) {
        "completed" -> OrderStatus.Completed
        "charging" -> OrderStatus.InProgress
        "pending_payment" -> OrderStatus.PendingPayment // 待支付状态
        else -> OrderStatus.Completed
    }
    
    val isPaid = this.orderStatus == "completed" && paymentId != null
    
    // 格式化时间（处理 null 值）
    val formattedStartTime = startTime?.let { formatDateTime(it) } ?: ""
    val formattedEndTime = endTime?.let { formatDateTime(it) } ?: ""
    
    return OrderMock(
        id = orderId,
        type = orderType,
        paid = isPaid,
        stationName = locationName,
        address = locationAddress,
        startTime = formattedStartTime,
        endTime = formattedEndTime,
        amount = amount,
        status = statusEnum
    )
}

/**
 * 将API返回的Order转换为OrderDetailUi
 */
private fun Order.toOrderDetailUi(): OrderDetailUi {
    val orderType = when (serviceType) {
        "recharge" -> OrderType.Charging
        "swap" -> OrderType.Swap
        else -> OrderType.Charging
    }
    
    val statusEnum = when (this.orderStatus) {
        "completed" -> OrderStatus.Completed
        "charging" -> OrderStatus.InProgress
        "pending_payment" -> OrderStatus.PendingPayment // 待支付状态
        else -> OrderStatus.Completed
    }
    
    // 格式化时间（处理 null 值）
    val formattedStartTime = startTime?.let { formatDateTime(it) } ?: ""
    val formattedEndTime = endTime?.let { formatDateTime(it) } ?: formattedStartTime
    
    // 计算时长（简化处理）
    val duration = calculateDuration(startTime, endTime)
    
    // 解析计费策略信息（仅充电订单）
    var policyName: String? = null
    var basePrice: Double? = null
    var peakPrice: Double? = null
    
    if (orderType == OrderType.Charging && priceStrategy != null) {
        policyName = priceStrategy.policyName
        
        // 解析 ruleDefinition JSON
        priceStrategy.ruleDefinition?.let { ruleDef ->
            try {
                val json = org.json.JSONObject(ruleDef)
                basePrice = json.optDouble("basePrice", Double.NaN).takeIf { !it.isNaN() }
                peakPrice = json.optDouble("peakPrice", Double.NaN).takeIf { !it.isNaN() }
            } catch (e: Exception) {
                // JSON解析失败，忽略
            }
        }
    }
    
    // 格式化计费信息（充电订单显示计费策略，换电订单显示固定单价）
    val unitPrice = if (orderType == OrderType.Charging) {
        // 如果有计费策略名称，显示策略名称
        policyName ?: "—"
    } else {
        "5 元/次"
    }
    // 如果rawOrderId为空，尝试从orderId字符串中解析数字ID
    // orderId 格式是：C/S + 日期(8位) + 订单ID(8位，可能前导0)
    // 例如：C2025121800000039 -> 39
    val extractedOrderId = rawOrderId ?: run {
        try {
            // 检查格式：以C或S开头，后面是日期和订单ID
            if ((orderId.startsWith("C") || orderId.startsWith("S")) && orderId.length >= 17) {
                // 提取最后8位作为订单ID（去掉前导0）
                val orderIdPart = orderId.substring(9) // 跳过C/S和8位日期
                orderIdPart.toLongOrNull()
            } else {
                // 如果不是标准格式，尝试直接提取所有数字
                val regex = Regex("\\d+")
                regex.find(orderId)?.value?.toLongOrNull()
            }
        } catch (e: Exception) {
            null
        }
    }
    
    // 格式化电量显示
    // 进行中的订单不显示电量，只有已完成或待支付的订单才显示
    val consumption = when {
        orderType == OrderType.Charging && statusEnum == OrderStatus.InProgress -> {
            "—" // 进行中的订单不显示电量
        }
        orderType == OrderType.Charging && powerUsed != null -> {
            String.format("%.2f kWh", powerUsed)
        }
        orderType == OrderType.Charging && powerUsed == null -> {
            "—" // 充电订单但电量数据为空
        }
        else -> {
            "—" // 换电订单不显示电量
        }
    }
    
    // 进行中的订单不显示完成时间
    val displayCompletedTime = if (statusEnum == OrderStatus.InProgress) {
        "—"
    } else {
        formattedEndTime
    }
    
    // 设备编号：充电订单显示"充电桩-{pileId}"，换电订单显示"电池-{batteryId}"
    val deviceNo = when {
        orderType == OrderType.Charging && pileId != null -> {
            "充电桩-${pileId}"
        }
        orderType == OrderType.Swap && batteryId != null -> {
            "电池-${batteryId}"
        }
        else -> {
            "设备-${orderId.takeLast(4)}"
        }
    }
    
    // 格式化支付完成时间
    val formattedPaymentTime = paymentFinishTime?.let { formatDateTime(it) }
    
    return OrderDetailUi(
        orderNo = orderId,
        status = statusEnum,
        serviceType = orderType,
        createdTime = formattedStartTime,
        completedTime = displayCompletedTime,
        stationName = locationName,
        stationAddress = locationAddress,
        deviceNo = deviceNo,
        duration = duration,
        consumption = consumption,
        unitPrice = unitPrice,
        totalAmount = amount,
        paymentMethod = paymentMethod, // 从API返回的paymentMethod字段获取
        paymentTime = formattedPaymentTime, // 从API返回的paymentFinishTime字段获取并格式化
        transactionNo = if (paymentId != null) "PAY-${paymentId}" else "—",
        rawOrderId = extractedOrderId, // 传递原始订单ID用于结束订单
        policyName = policyName,
        basePrice = basePrice,
        peakPrice = peakPrice,
        batteryId = batteryId // 换电订单的电池ID
    )
}

/**
 * 格式化日期时间
 */
private fun formatDateTime(dateTimeStr: String?): String {
    if (dateTimeStr == null || dateTimeStr.isBlank()) {
        return ""
    }
    
    return try {
        // 尝试解析 ISO 8601 格式: 2025-11-23T14:53:41
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val dateTime = LocalDateTime.parse(dateTimeStr, formatter)
        val displayFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        dateTime.format(displayFormatter)
    } catch (e: DateTimeParseException) {
        // 如果解析失败，返回原始字符串
        dateTimeStr
    } catch (e: Exception) {
        // 处理其他异常（如 NullPointerException）
        dateTimeStr
    }
}

/**
 * 计算时长
 */
private fun calculateDuration(startTime: String, endTime: String?): String {
    if (endTime == null) return "进行中"
    
    return try {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val start = LocalDateTime.parse(startTime, formatter)
        val end = LocalDateTime.parse(endTime, formatter)
        val duration = java.time.Duration.between(start, end)
        val hours = duration.toHours()
        val minutes = duration.toMinutes() % 60
        
        when {
            hours > 0 -> "${hours}小时${minutes}分钟"
            minutes > 0 -> "${minutes}分钟"
            else -> "小于1分钟"
        }
    } catch (e: Exception) {
        "—"
    }
}

