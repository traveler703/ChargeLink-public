package com.chargelink.worker.ui.workorder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.chargelink.worker.R
import com.chargelink.worker.data.api.ChargingStationDto
import com.chargelink.worker.data.api.FeedbackDto
import com.chargelink.worker.data.models.DeviceType
import com.chargelink.worker.data.models.WorkOrder
import com.chargelink.worker.data.models.WorkOrderStatus
import com.chargelink.worker.ui.theme.*
import kotlinx.coroutines.launch

/**
 * 从工单title中提取订单编号
 * 格式：用户反馈处理：订单反馈 - C2025122700000053
 */
private fun extractOrderNoFromTitle(title: String): String? {
    // 匹配 "用户反馈处理：订单反馈 - C2025122700000053" 格式
    val match = Regex("用户反馈处理[：:].*?[ -]+([CS]\\d+)").find(title)
    if (match != null && match.groupValues.size > 1) {
        return match.groupValues[1]
    }
    // 如果上面的正则不匹配，尝试更宽松的匹配：直接匹配订单号格式
    val match2 = Regex("([CS]\\d{15})").find(title)
    if (match2 != null && match2.groupValues.size > 1) {
        return match2.groupValues[1]
    }
    return null
}

/**
 * 解析图片URL列表（逗号分隔的字符串）
 */
private fun parseImageUrls(imageUrls: String?): List<String> {
    if (imageUrls.isNullOrBlank()) {
        android.util.Log.d("WorkOrderDetail", "parseImageUrls: imageUrls为空或null")
        return emptyList()
    }
    val urls = imageUrls.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    android.util.Log.d("WorkOrderDetail", "parseImageUrls: 输入='$imageUrls', 解析出${urls.size}个URL: $urls")
    return urls
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkOrderDetail(
    workOrder: WorkOrder,
    onClose: () -> Unit,
    onStatusUpdate: (String, WorkOrderStatus, String?) -> Unit,
    onCompleteWorkOrder: (String, String) -> Unit,
    getStationInfo: suspend (String?, String?, DeviceType) -> Result<ChargingStationDto>,
    getFeedbacksByOrderNo: suspend (String) -> Result<List<FeedbackDto>>,
    modifier: Modifier = Modifier
) {
    var stationInfo by remember { mutableStateOf<ChargingStationDto?>(null) }
    var isLoadingStation by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf("") }
    var relatedFeedbacks by remember { mutableStateOf<List<FeedbackDto>>(emptyList()) }
    var isLoadingFeedbacks by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val isPending = workOrder.status == WorkOrderStatus.PENDING

    // 提取所有反馈图片URL
    val allFeedbackImages = remember(relatedFeedbacks) {
        val images = relatedFeedbacks.flatMap { feedback ->
            android.util.Log.d("WorkOrderDetail", "处理反馈 ${feedback.feedbackId}, imageUrls字符串: ${feedback.imageUrls}")
            parseImageUrls(feedback.imageUrls)
        }
        android.util.Log.d("WorkOrderDetail", "最终提取到的图片URL列表 (${images.size}张): $images")
        images
    }

    // 加载站点信息和关联反馈
    LaunchedEffect(workOrder) {
        isLoadingStation = true
        val deviceId = if (workOrder.deviceNumber == "未知设备") null else workOrder.deviceNumber
        val result = getStationInfo(
            if (workOrder.stationId == "0" || workOrder.stationId.isEmpty()) null else workOrder.stationId,
            deviceId,
            workOrder.deviceType
        )
        result.onSuccess { station ->
            stationInfo = station
        }
        isLoadingStation = false

        // 从工单title中提取订单号并加载关联反馈
        val orderNo = extractOrderNoFromTitle(workOrder.title)
        android.util.Log.d("WorkOrderDetail", "工单title: ${workOrder.title}, 提取的订单号: $orderNo")
        if (orderNo != null) {
            isLoadingFeedbacks = true
            val feedbacksResult = getFeedbacksByOrderNo(orderNo)
            feedbacksResult.onSuccess { feedbacks ->
                android.util.Log.d("WorkOrderDetail", "查询到的反馈数量: ${feedbacks.size}")
                // 只保留有图片的反馈
                val feedbacksWithImages = feedbacks.filter { 
                    val hasImages = it.imageUrls != null && it.imageUrls.trim().isNotEmpty()
                    android.util.Log.d("WorkOrderDetail", "反馈 ${it.feedbackId} imageUrls: ${it.imageUrls}, hasImages: $hasImages")
                    hasImages
                }
                android.util.Log.d("WorkOrderDetail", "有图片的反馈数量: ${feedbacksWithImages.size}")
                relatedFeedbacks = feedbacksWithImages
            }.onFailure { exception ->
                android.util.Log.e("WorkOrderDetail", "加载反馈失败", exception)
                relatedFeedbacks = emptyList()
            }
            isLoadingFeedbacks = false
        } else {
            android.util.Log.d("WorkOrderDetail", "无法从工单title中提取订单号")
            relatedFeedbacks = emptyList()
        }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 头部
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.work_order_detail),
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cancel)
                        )
                    }
                }

                Divider()

                // 内容
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // 工单编号
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                tint = Orange600,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = workOrder.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Badge(
                            containerColor = if (isPending) {
                                getStatusColor(WorkOrderStatus.PENDING).first
                            } else {
                                getStatusColor(workOrder.status).first
                            },
                            contentColor = if (isPending) {
                                getStatusColor(WorkOrderStatus.PENDING).second
                            } else {
                                getStatusColor(workOrder.status).second
                            }
                        ) {
                            Text(
                                text = if (isPending) {
                                    "待处理"
                                } else {
                                    getStatusLabel(workOrder.status)
                                }
                            )
                        }
                    }

                    // 站点信息
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(Gray50)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = Gray400,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "充换电站点",
                                style = MaterialTheme.typography.labelMedium,
                                color = Gray500
                            )
                        }
                        if (isLoadingStation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            stationInfo?.let { station ->
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "站点编号：",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Gray600
                                        )
                                        Text(
                                            text = station.stationId.toString(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Gray900
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "站点名称：",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Gray600
                                        )
                                        Text(
                                            text = station.stationName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Gray900
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "站点地址：",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Gray600
                                        )
                                        Text(
                                            text = station.locationAddress,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Gray900
                                        )
                                    }
                                }
                            } ?: run {
                                Text(
                                    text = "无法加载站点信息",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Gray600
                                )
                            }
                        }
                    }

                    // 设备信息
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(Gray50)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "设备信息",
                            style = MaterialTheme.typography.labelMedium,
                            color = Gray500
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Badge(
                                containerColor = getDeviceTypeColor(workOrder.deviceType).first,
                                contentColor = getDeviceTypeColor(workOrder.deviceType).second
                            ) {
                                Text(getDeviceTypeLabel(workOrder.deviceType))
                            }
                            Text(
                                text = workOrder.deviceNumber,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            text = "故障描述",
                            style = MaterialTheme.typography.labelMedium,
                            color = Gray500
                        )
                        Text(
                            text = workOrder.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Gray700
                        )
                    }

                    // 时间信息
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(Gray50)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = Gray400,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "发起时间",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Gray500
                                )
                                Text(
                                    text = workOrder.createdAt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Gray700
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = Gray400,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "截止时间",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Gray500
                                )
                                Text(
                                    text = workOrder.deadline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Gray700
                                )
                            }
                        }
                    }

                    // 关联反馈图片区域
                    if (allFeedbackImages.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(Gray50)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = Gray400,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "关联反馈图片",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Gray500
                                )
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(allFeedbackImages) { imageUrl ->
                                    android.util.Log.d("WorkOrderDetail", "渲染图片: $imageUrl")
                                    Box(
                                        modifier = Modifier
                                            .size(100.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .background(Gray200)
                                    ) {
                                        AsyncImage(
                                            model = imageUrl,
                                            contentDescription = "反馈图片",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop,
                                            onError = { errorState ->
                                                // 图片加载失败
                                                val error = errorState.result.throwable
                                                android.util.Log.e("WorkOrderDetail", "图片加载失败: $imageUrl")
                                                android.util.Log.e("WorkOrderDetail", "错误类型: ${error?.javaClass?.simpleName}")
                                                android.util.Log.e("WorkOrderDetail", "错误信息: ${error?.message}")
                                                error?.printStackTrace()
                                            },
                                            onSuccess = {
                                                android.util.Log.d("WorkOrderDetail", "图片加载成功: $imageUrl")
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 操作按钮（仅待处理工单显示）
                    if (isPending) {
                        Button(
                            onClick = {
                                showFeedbackDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Green600
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.maintenance_success))
                        }
                    }
                }
            }
        }
    }
    
    // 维修反馈输入弹窗
    if (showFeedbackDialog) {
        AlertDialog(
            onDismissRequest = { 
                showFeedbackDialog = false
                feedbackText = ""
            },
            title = {
                Text("维修反馈")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "请输入维修反馈：",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("请输入维修反馈内容...") },
                        maxLines = 5,
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (feedbackText.isNotBlank()) {
                            onCompleteWorkOrder(workOrder.id, feedbackText)
                            showFeedbackDialog = false
                            feedbackText = ""
                            onClose()
                        }
                    },
                    enabled = feedbackText.isNotBlank()
                ) {
                    Text("提交")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFeedbackDialog = false
                        feedbackText = ""
                    }
                ) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun InfoCard(
    title: String,
    content: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(Gray50)
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Gray400,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Gray500
            )
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = Gray900
            )
        }
    }
}

@Composable
private fun getDeviceTypeLabel(type: DeviceType): String {
    return when (type) {
        DeviceType.CHARGER -> "充电桩"
        DeviceType.CABINET -> "换电柜"
        DeviceType.BATTERY -> "电池"
    }
}

@Composable
private fun getDeviceTypeColor(type: DeviceType): Pair<Color, Color> {
    return when (type) {
        DeviceType.CHARGER -> Blue100 to Blue700
        DeviceType.CABINET -> Purple100 to Purple700
        DeviceType.BATTERY -> Green100 to Green700
    }
}

@Composable
private fun getStatusLabel(status: WorkOrderStatus): String {
    return when (status) {
        WorkOrderStatus.PENDING -> "待处理"
        WorkOrderStatus.SUCCESS -> "维修成功"
        WorkOrderStatus.FAILED -> "维修失败"
        WorkOrderStatus.PARTS_NEEDED -> "需要零部件"
    }
}

@Composable
private fun getStatusColor(status: WorkOrderStatus): Pair<Color, Color> {
    return when (status) {
        WorkOrderStatus.PENDING -> Orange100 to Orange700
        WorkOrderStatus.SUCCESS -> Green100 to Green700
        WorkOrderStatus.FAILED -> Red100 to Red700
        WorkOrderStatus.PARTS_NEEDED -> Yellow100 to Yellow700
    }
}

