package com.chargelink.worker.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chargelink.worker.R
import com.chargelink.worker.data.models.Station
import com.chargelink.worker.data.models.WorkOrder
import com.chargelink.worker.data.models.WorkOrderStatus
import com.chargelink.worker.ui.home.components.StationList
import com.chargelink.worker.ui.home.components.StationMap
import com.chargelink.worker.ui.home.components.StationWorkOrdersDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    stations: List<Station>,
    workOrders: List<WorkOrder>,
    onWorkOrderClick: (WorkOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    var viewMode by remember { mutableStateOf<ViewMode>(ViewMode.Map) }
    var selectedStation by remember { mutableStateOf<Station?>(null) }
    var hideEmptyStations by remember { mutableStateOf(false) }

    // 按工单数量排序（从多到少）
    val sortedStations = remember(stations) {
        stations.sortedByDescending { it.workOrderCount }
    }

    // 根据开关状态过滤站点
    val displayStations = remember(sortedStations, hideEmptyStations) {
        if (hideEmptyStations) {
            sortedStations.filter { it.workOrderCount > 0 }
        } else {
            sortedStations
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 头部
        Text(
            text = stringResource(R.string.pending_stations),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 视图切换按钮和过滤开关
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 视图切换按钮
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = viewMode == ViewMode.Map,
                    onClick = { viewMode = ViewMode.Map },
                    label = { Text(stringResource(R.string.map)) }
                )
                FilterChip(
                    selected = viewMode == ViewMode.List,
                    onClick = { viewMode = ViewMode.List },
                    label = { Text(stringResource(R.string.list)) }
                )
            }

            // 隐藏无工单站点开关
            if (viewMode == ViewMode.List) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "隐藏无工单",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Switch(
                        checked = hideEmptyStations,
                        onCheckedChange = { hideEmptyStations = it }
                    )
                }
            }
        }

        // 主内容区
        Box(modifier = Modifier.weight(1f)) {
            when (viewMode) {
                ViewMode.Map -> {
                    StationMap(
                        stations = if (hideEmptyStations) displayStations else stations,
                        onStationClick = { selectedStation = it },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                ViewMode.List -> {
                    StationList(
                        stations = displayStations,
                        onStationClick = { selectedStation = it },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    // 站点工单对话框
    selectedStation?.let { station ->
        StationWorkOrdersDialog(
            station = station,
            workOrders = workOrders.filter { 
                it.stationId == station.id && 
                it.status == WorkOrderStatus.PENDING 
            },
            onDismiss = { selectedStation = null },
            onWorkOrderClick = { workOrder ->
                selectedStation = null
                onWorkOrderClick(workOrder)
            }
        )
    }
}

enum class ViewMode {
    Map, List
}

