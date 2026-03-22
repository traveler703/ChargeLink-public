package com.chargelink.worker.ui.workorder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chargelink.worker.R
import com.chargelink.worker.data.models.DeviceType
import com.chargelink.worker.data.models.WorkOrder
import com.chargelink.worker.data.models.WorkOrderStatus
import java.text.SimpleDateFormat
import java.util.*

// 判断工单是否紧急（已过期或距离截止日期不足48小时）
private fun isUrgent(deadline: String): Boolean {
    return try {
        // 支持两种格式：yyyy-MM-dd HH:mm:ss 和 yyyy-MM-dd HH:mm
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkOrdersPage(
    workOrders: List<WorkOrder>,
    isLoading: Boolean,
    onWorkOrderClick: (WorkOrder) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf<WorkOrderTab>(WorkOrderTab.Pending) }
    var deviceFilter by remember { mutableStateOf<DeviceFilter>(DeviceFilter.All) }
    var sortType by remember { mutableStateOf<SortType>(SortType.Deadline) }

    val pendingOrders = workOrders.filter { it.status == WorkOrderStatus.PENDING }
    val processedOrders = workOrders.filter { it.status != WorkOrderStatus.PENDING }

    val filteredAndSortedOrders = remember(activeTab, deviceFilter, sortType, pendingOrders, processedOrders) {
        val ordersToProcess = if (activeTab == WorkOrderTab.Pending) pendingOrders else processedOrders

        val filtered = if (deviceFilter == DeviceFilter.All) {
            ordersToProcess
        } else {
            ordersToProcess.filter {
                when (deviceFilter) {
                    DeviceFilter.Charger -> it.deviceType == DeviceType.CHARGER
                    DeviceFilter.Cabinet -> it.deviceType == DeviceType.CABINET
                    DeviceFilter.Battery -> it.deviceType == DeviceType.BATTERY
                    DeviceFilter.All -> true
                }
            }
        }

        filtered.sortedWith(compareBy<WorkOrder> {
            // 紧急工单优先：已过期或距离截止日期不足48小时
            val isUrgent = it.status == WorkOrderStatus.PENDING && isUrgent(it.deadline)
            !isUrgent // false (紧急) 排在前面，true (非紧急) 排在后面
        }.thenBy {
            when (sortType) {
                SortType.Deadline -> {
                    try {
                        // 支持两种格式：yyyy-MM-dd HH:mm:ss 和 yyyy-MM-dd HH:mm
                        val dateFormat = try {
                            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        } catch (e: Exception) {
                            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                        }
                        val deadlineDate = try {
                            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(it.deadline)
                                ?: SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).parse(it.deadline)
                        } catch (e: Exception) {
                            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).parse(it.deadline)
                        }
                        deadlineDate?.time ?: Long.MAX_VALUE
                    } catch (e: Exception) {
                        Long.MAX_VALUE
                    }
                }
                SortType.Distance -> it.distance
                SortType.Amount -> -it.amount // 金额从高到低
            }
        })
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 头部
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.my_work_orders),
                style = MaterialTheme.typography.titleLarge
            )

            // 刷新按钮
            IconButton(
                onClick = onRefresh,
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "刷新工单",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 标签页切换
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            FilterChip(
                selected = activeTab == WorkOrderTab.Pending,
                onClick = { activeTab = WorkOrderTab.Pending },
                label = {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.pending))
                        if (pendingOrders.isNotEmpty()) {
                            Badge {
                                Text(pendingOrders.size.toString())
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilterChip(
                selected = activeTab == WorkOrderTab.Processed,
                onClick = { activeTab = WorkOrderTab.Processed },
                label = {
                    Text(stringResource(R.string.processed))
                },
                modifier = Modifier.weight(1f)
            )
        }

        // 筛选和排序控制
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 设备类型筛选
            var showDeviceFilterMenu by remember { mutableStateOf(false) }
            Box(modifier = Modifier.weight(1f)) {
                FilterChip(
                    selected = false,
                    onClick = { showDeviceFilterMenu = true },
                    label = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(getDeviceFilterLabel(deviceFilter))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = showDeviceFilterMenu,
                    onDismissRequest = { showDeviceFilterMenu = false }
                ) {
                    DeviceFilter.values().forEach { filter ->
                        DropdownMenuItem(
                            text = { Text(getDeviceFilterLabel(filter)) },
                            onClick = {
                                deviceFilter = filter
                                showDeviceFilterMenu = false
                            }
                        )
                    }
                }
            }

            // 排序方式
            var showSortMenu by remember { mutableStateOf(false) }
            Box(modifier = Modifier.weight(1f)) {
                FilterChip(
                    selected = false,
                    onClick = { showSortMenu = true },
                    label = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(getSortTypeLabel(sortType))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    SortType.values().forEach { sort ->
                        DropdownMenuItem(
                            text = { Text(getSortTypeLabel(sort)) },
                            onClick = {
                                sortType = sort
                                showSortMenu = false
                            }
                        )
                    }
                }
            }
        }

        // 工单列表
        if (filteredAndSortedOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no_work_orders),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredAndSortedOrders) { workOrder ->
                    WorkOrderCard(
                        workOrder = workOrder,
                        onClick = { onWorkOrderClick(workOrder) }
                    )
                }
            }
        }
    }
}

enum class WorkOrderTab {
    Pending, Processed
}

enum class DeviceFilter {
    All, Charger, Cabinet, Battery
}

enum class SortType {
    Deadline, Distance, Amount
}

@Composable
private fun getDeviceFilterLabel(filter: DeviceFilter): String {
    return when (filter) {
        DeviceFilter.All -> stringResource(R.string.all)
        DeviceFilter.Charger -> stringResource(R.string.charger)
        DeviceFilter.Cabinet -> stringResource(R.string.cabinet)
        DeviceFilter.Battery -> stringResource(R.string.battery)
    }
}

@Composable
private fun getSortTypeLabel(sort: SortType): String {
    return when (sort) {
        SortType.Deadline -> stringResource(R.string.deadline)
        SortType.Distance -> stringResource(R.string.distance)
        SortType.Amount -> stringResource(R.string.amount)
    }
}

