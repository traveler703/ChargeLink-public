package com.chargelink.worker.ui.workorder

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chargelink.worker.data.models.DeviceType
import com.chargelink.worker.data.models.WorkOrder
import com.chargelink.worker.data.models.WorkOrderStatus
import com.chargelink.worker.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkOrderCard(
    workOrder: WorkOrder,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUrgent = workOrder.status == WorkOrderStatus.PENDING && isUrgent(workOrder.deadline)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 头部：工单编号和状态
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
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = workOrder.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isUrgent) {
                        Badge(
                            containerColor = Red100,
                            contentColor = Red700
                        ) {
                            Text(
                                text = "紧急",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    if (workOrder.status != WorkOrderStatus.PENDING) {
                        Badge(
                            containerColor = getStatusColor(workOrder.status).first,
                            contentColor = getStatusColor(workOrder.status).second
                        ) {
                            Text(
                                text = getStatusLabel(workOrder.status),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 站点信息
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Gray600,
                    modifier = Modifier.size(16.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 显示站点编号（总是显示）
                    Text(
                        text = if (workOrder.stationId.isNotEmpty() && workOrder.stationId != "0") {
                            "编号：${workOrder.stationId}"
                        } else {
                            "编号：待查询"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (workOrder.stationId.isNotEmpty() && workOrder.stationId != "0") {
                            Gray600
                        } else {
                            Gray500
                        }
                    )
                    // 显示站点名称
                    Text(
                        text = workOrder.stationName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Gray600
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 设备信息
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Badge(
                    containerColor = getDeviceTypeColor(workOrder.deviceType).first,
                    contentColor = getDeviceTypeColor(workOrder.deviceType).second
                ) {
                    Text(
                        text = getDeviceTypeLabel(workOrder.deviceType),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Text(
                    text = workOrder.deviceNumber,
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray700
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 故障描述
            Text(
                text = workOrder.description,
                style = MaterialTheme.typography.bodySmall,
                color = Gray600
            )

            Spacer(modifier = Modifier.height(12.dp))

            Divider()

            Spacer(modifier = Modifier.height(12.dp))

            // 底部信息
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = Gray500,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = workOrder.deadline,
                        style = MaterialTheme.typography.labelSmall,
                        color = Gray500
                    )
                }
            }
        }
    }
}

private fun isUrgent(deadline: String): Boolean {
    return try {
        // 支持两种格式：yyyy-MM-dd HH:mm 和 yyyy-MM-dd HH:mm:ss
        val dateFormat = try {
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        } catch (e: Exception) {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        }
        val deadlineDate = try {
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(deadline)
                ?: SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).parse(deadline)
        } catch (e: Exception) {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).parse(deadline)
        }
        val now = Date()
        deadlineDate?.let {
            val timeDiff = it.time - now.time
            // 已过期或距离截止日期不足48小时
            timeDiff <= 48 * 60 * 60 * 1000
        } ?: false
    } catch (e: Exception) {
        false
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
private fun getDeviceTypeColor(type: DeviceType): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> {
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
private fun getStatusColor(status: WorkOrderStatus): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> {
    return when (status) {
        WorkOrderStatus.PENDING -> Orange100 to Orange700
        WorkOrderStatus.SUCCESS -> Green100 to Green700
        WorkOrderStatus.FAILED -> Red100 to Red700
        WorkOrderStatus.PARTS_NEEDED -> Yellow100 to Yellow700
    }
}

