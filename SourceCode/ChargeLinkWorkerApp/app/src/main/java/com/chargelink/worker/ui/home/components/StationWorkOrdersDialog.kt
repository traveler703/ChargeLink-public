package com.chargelink.worker.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chargelink.worker.R
import com.chargelink.worker.data.models.DeviceType
import com.chargelink.worker.data.models.Station
import com.chargelink.worker.data.models.WorkOrder
import com.chargelink.worker.data.models.WorkOrderStatus
import com.chargelink.worker.ui.theme.*
import androidx.compose.ui.platform.LocalContext
import com.chargelink.worker.utils.NavigationHelper

@Composable
fun StationWorkOrdersDialog(
    station: Station,
    workOrders: List<WorkOrder>,
    onDismiss: () -> Unit,
    onWorkOrderClick: (WorkOrder) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "${station.name} - 维修工单")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 导航按钮
                val context = LocalContext.current
                OutlinedButton(
                    onClick = { NavigationHelper.navigateToStation(context, station) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "导航到站点")
                }


                if (workOrders.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_station_work_orders),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    workOrders.forEach { workOrder ->
                        SimpleWorkOrderItem(
                            workOrder = workOrder,
                            onClick = {
                                onWorkOrderClick(workOrder)
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun SimpleWorkOrderItem(
    workOrder: WorkOrder,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 设备类型图标
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(8.dp),
            color = when (workOrder.deviceType) {
                DeviceType.CHARGER -> Blue100
                DeviceType.BATTERY -> Green100
                DeviceType.CABINET -> Purple100
            }
        ) {
            Icon(
                imageVector = when (workOrder.deviceType) {
                    DeviceType.CHARGER -> Icons.Default.ElectricBolt
                    DeviceType.BATTERY -> Icons.Default.BatteryFull
                    DeviceType.CABINET -> Icons.Default.Settings
                },
                contentDescription = null,
                modifier = Modifier.padding(8.dp),
                tint = when (workOrder.deviceType) {
                    DeviceType.CHARGER -> Blue700
                    DeviceType.BATTERY -> Green700
                    DeviceType.CABINET -> Purple700
                }
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            // 工单标题
            Text(
                text = workOrder.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 设备信息
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${getDeviceTypeLabel(workOrder.deviceType)} · ${workOrder.deviceNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 状态
        Badge(
            containerColor = when (workOrder.status) {
                WorkOrderStatus.PENDING -> Orange100
                WorkOrderStatus.SUCCESS -> Green100
                WorkOrderStatus.FAILED -> Red100
                WorkOrderStatus.PARTS_NEEDED -> Yellow100
            },
            contentColor = when (workOrder.status) {
                WorkOrderStatus.PENDING -> Orange700
                WorkOrderStatus.SUCCESS -> Green700
                WorkOrderStatus.FAILED -> Red700
                WorkOrderStatus.PARTS_NEEDED -> Yellow700
            }
        ) {
            Text(
                text = when (workOrder.status) {
                    WorkOrderStatus.PENDING -> "待处理"
                    WorkOrderStatus.SUCCESS -> "已完成"
                    WorkOrderStatus.FAILED -> "失败"
                    WorkOrderStatus.PARTS_NEEDED -> "需零件"
                },
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun getDeviceTypeLabel(type: DeviceType): String {
    return when (type) {
        DeviceType.CHARGER -> "充电桩"
        DeviceType.CABINET -> "其他"
        DeviceType.BATTERY -> "电池"
    }
}

