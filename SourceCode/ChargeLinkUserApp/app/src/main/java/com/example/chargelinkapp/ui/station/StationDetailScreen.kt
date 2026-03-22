package com.example.chargelinkapp.ui.station

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.chargelinkapp.data.model.*
import com.example.chargelinkapp.data.model.BatteryDetail
import com.example.chargelinkapp.ui.viewmodel.DetailTab
import com.example.chargelinkapp.ui.viewmodel.StationDetailViewModel
import com.example.chargelinkapp.utils.NavigationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationDetailScreen(
    stationId: Int,
    station: Station,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: StationDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(stationId) {
        viewModel.loadStationDetail(stationId)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("站点详情") },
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
            BottomActionBar(
                station = station,
                onScanCode = { onNavigate("qrScanner") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9FAFB))
                .padding(paddingValues)
        ) {
            // Tabs
            TabRow(
                selectedTabIndex = if (uiState.activeTab == DetailTab.CHARGING) 0 else 1,
                containerColor = Color.White
            ) {
                Tab(
                    selected = uiState.activeTab == DetailTab.CHARGING,
                    onClick = { viewModel.setActiveTab(DetailTab.CHARGING) },
                    text = { Text("充电桩") }
                )
                Tab(
                    selected = uiState.activeTab == DetailTab.SWAP,
                    onClick = { viewModel.setActiveTab(DetailTab.SWAP) },
                    text = { Text("换电柜") }
                )
            }
            
            // Tab Content
            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState.activeTab) {
                    DetailTab.CHARGING -> {
                        ChargingPilesTab(
                            station = station,
                            isFavorite = uiState.isFavorite,
                            onToggleFavorite = { viewModel.toggleFavorite() },
                            chargingPiles = uiState.chargingPiles,
                            onScanCode = { onNavigate("qrScanner") }
                        )
                    }
                    DetailTab.SWAP -> {
                        BatterySlotsTab(
                            station = station,
                            isFavorite = uiState.isFavorite,
                            onToggleFavorite = { viewModel.toggleFavorite() },
                            batteryCabinets = uiState.batteryCabinets,
                            selectedSlot = uiState.selectedDevice as? BatterySlot,
                            onSlotClick = { viewModel.setSelectedDevice(it) },
                            onScanCode = { onNavigate("qrScanner") }
                        )
                    }
                }
            }
        }
        
        // Device Detail Dialog
        uiState.selectedDevice?.let { device ->
            if (device is BatterySlot) {
                BatterySlotDetailDialog(
                    slot = device,
                    batteryDetail = uiState.selectedBatteryDetail,
                    batteryDetailError = uiState.batteryDetailError,
                    onDismiss = { viewModel.setSelectedDevice(null) },
                    onSelect = {
                        viewModel.setSelectedDevice(null)
                        onNavigate("qrScanner")
                    }
                )
            }
        }
    }
}

@Composable
fun StationOverviewBar(
    station: Station,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF3F4F6))
            .padding(horizontal = 8.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = station.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Surface(
                        color = if (station.status == StationStatus.AVAILABLE) {
                            Color(0xFF32CD32)
                        } else {
                            Color(0xFF9CA3AF)
                        },
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = if (station.status == StationStatus.AVAILABLE) "营业中" else "已关闭",
                            fontSize = 12.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = station.address,
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280)
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "距您 ${formatDistance(station.distance)}",
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }
            
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "收藏",
                    tint = if (isFavorite) Color(0xFFEF4444) else Color(0xFFD1D5DB),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
    
    Divider(color = Color(0xFFE5E7EB))
}

@Composable
fun ChargingPilesTab(
    station: Station,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    chargingPiles: List<ChargingPile>,
    onScanCode: () -> Unit
) {
    if (chargingPiles.isEmpty()) {
        EmptyState(
            icon = Icons.Default.Power,
            title = "暂无充电桩",
            description = "该站点暂未配置充电桩设备"
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Station Overview Bar
            item {
                StationOverviewBar(
                    station = station,
                    isFavorite = isFavorite,
                    onToggleFavorite = onToggleFavorite
                )
            }
            
            // Summary Card
            item {
                ChargingPilesSummaryCard(chargingPiles = chargingPiles)
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Section Title
            item {
                Text(
                    text = "可用充电桩",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            // Charging Piles List
            items(chargingPiles) { pile ->
                ChargingPileCard(
                    pile = pile,
                    onScanCode = onScanCode
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun ChargingPilesSummaryCard(chargingPiles: List<ChargingPile>) {
    val stats = remember(chargingPiles) {
        val total = chargingPiles.size
        val available = chargingPiles.count { it.status == ChargingPileStatus.AVAILABLE }
        val charging = chargingPiles.count { it.status == ChargingPileStatus.CHARGING }
        val fault = chargingPiles.count { it.status == ChargingPileStatus.FAULT }
        SummaryStats(total, available, charging, fault)
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "充电桩概览",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryItem("总数", "${stats.total}", Color(0xFF111827))
                SummaryItem("空闲", "${stats.available}", Color(0xFF32CD32))
                SummaryItem("占用", "${stats.charging}", Color(0xFFFFA500))
                SummaryItem("故障", "${stats.fault}", Color(0xFFEF4444))
            }
        }
    }
}

data class SummaryStats(
    val total: Int,
    val available: Int,
    val charging: Int,
    val fault: Int
)

@Composable
fun SummaryItem(label: String, value: String, valueColor: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFF6B7280)
        )
    }
}

@Composable
fun ChargingPileCard(
    pile: ChargingPile,
    onScanCode: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = when (pile.status) {
                            ChargingPileStatus.AVAILABLE -> Color(0xFF32CD32).copy(alpha = 0.1f)
                            ChargingPileStatus.FAULT -> Color(0xFFEF4444).copy(alpha = 0.1f)
                            else -> Color(0xFFFFA500).copy(alpha = 0.1f)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Power,
                    contentDescription = null,
                    tint = when (pile.status) {
                        ChargingPileStatus.AVAILABLE -> Color(0xFF32CD32)
                        ChargingPileStatus.FAULT -> Color(0xFFEF4444)
                        else -> Color(0xFFFFA500)
                    },
                    modifier = Modifier.size(24.dp)
                )
            }
            
            // Info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = pile.id,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    StatusBadge(
                        status = pile.status,
                        remainingTime = pile.remainingTime
                    )
                    if (pile.power == "7kW" && pile.status == ChargingPileStatus.AVAILABLE) {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, Color(0xFF1E90FF))
                        ) {
                            Text(
                                text = "推荐",
                                fontSize = 10.sp,
                                color = Color(0xFF1E90FF),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "功率: ${pile.power} ${if (pile.power == "7kW") "(快充)" else "(慢充)"}",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Power,
                            contentDescription = null,
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "接口: ${pile.type}",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "¥${pile.price}/度",
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${pile.rating}",
                                fontSize = 14.sp,
                                color = Color(0xFF111827)
                            )
                        }
                    }
                    
                    Button(
                        onClick = onScanCode,
                        enabled = pile.status == ChargingPileStatus.AVAILABLE,
                        modifier = Modifier.height(32.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (pile.status == ChargingPileStatus.AVAILABLE) {
                                Color(0xFF1E90FF)
                            } else {
                                Color(0xFF9CA3AF)
                            }
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = if (pile.status == ChargingPileStatus.AVAILABLE) "扫码充电" else "不可用",
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    status: ChargingPileStatus,
    remainingTime: Int?
) {
    val (color, label) = when (status) {
        ChargingPileStatus.AVAILABLE -> Color(0xFF32CD32) to "空闲"
        ChargingPileStatus.CHARGING -> Color(0xFFFFA500) to if (remainingTime != null) "充电中 (剩余${remainingTime}分钟)" else "充电中"
        ChargingPileStatus.FAULT -> Color(0xFFEF4444) to "故障"
        ChargingPileStatus.OFFLINE -> Color(0xFF9CA3AF) to "离线"
    }
    
    Surface(
        color = color,
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun BatterySlotsTab(
    station: Station,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    batteryCabinets: List<BatteryCabinetDetail>,
    selectedSlot: BatterySlot?,
    onSlotClick: (BatterySlot) -> Unit,
    onScanCode: () -> Unit
) {
    if (batteryCabinets.isEmpty()) {
        EmptyState(
            icon = Icons.Default.BatteryChargingFull,
            title = "暂无换电柜",
            description = "该站点暂未配置换电柜或槽位"
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Station Overview Bar
            item {
                StationOverviewBar(
                    station = station,
                    isFavorite = isFavorite,
                    onToggleFavorite = onToggleFavorite
                )
            }
            
            item {
                BatteryCabinetSummaryCard(batteryCabinets = batteryCabinets)
            }

            items(batteryCabinets) { cabinet ->
                BatteryCabinetCard(
                    cabinet = cabinet,
                    selectedSlot = selectedSlot,
                    onSlotClick = onSlotClick
                )
            }

            item {
                val fullCount = batteryCabinets.flatMap { it.slots }
                    .count { it.status == BatterySlotStatus.FULL }
                Button(
                    onClick = onScanCode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = fullCount > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E90FF)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (fullCount > 0) "扫码换电" else "暂无满电电池",
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }

            item {
                ServiceInfoCard()
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun BatteryCabinetSummaryCard(batteryCabinets: List<BatteryCabinetDetail>) {
    val stats = remember(batteryCabinets) {
        val slots = batteryCabinets.flatMap { it.slots }
        val total = slots.size
        val full = slots.count { it.status == BatterySlotStatus.FULL }
        val charging = slots.count { it.status == BatterySlotStatus.CHARGING }
        val others = slots.count { it.status == BatterySlotStatus.EMPTY || it.status == BatterySlotStatus.FAULT }
        SummaryStats(total, full, charging, others)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "换电柜概览",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Text(
                text = "换电柜数量：${batteryCabinets.size}",
                fontSize = 14.sp,
                color = Color(0xFF6B7280),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryItem("总仓位", "${stats.total}", Color(0xFF111827))
                SummaryItem("满电", "${stats.available}", Color(0xFF32CD32))
                SummaryItem("充电中", "${stats.charging}", Color(0xFFFFA500))
                SummaryItem("空仓/故障", "${stats.fault}", Color(0xFF9CA3AF))
            }
        }
    }
}

@Composable
fun BatteryCabinetCard(
    cabinet: BatteryCabinetDetail,
    selectedSlot: BatterySlot?,
    onSlotClick: (BatterySlot) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = cabinet.cabinetName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Text(
                        text = "可用槽位：${cabinet.availableSlots ?: 0}/${cabinet.totalSlots ?: "--"}",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
                CabinetStatusBadge(status = cabinet.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (cabinet.slots.isEmpty()) {
                Text(
                    text = "该换电柜暂无槽位数据",
                    fontSize = 12.sp,
                    color = Color(0xFF9CA3AF)
                )
            } else {
                val rows = (cabinet.slots.size + 3) / 4
                val gridHeight = (rows.coerceAtLeast(1) * 110).dp
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(gridHeight)
                ) {
                    items(cabinet.slots) { slot ->
                        BatterySlotCard(
                            slot = slot,
                            isSelected = selectedSlot?.id == slot.id,
                            onClick = { onSlotClick(slot) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun CabinetStatusBadge(status: String) {
    val (color, label) = when (status.lowercase()) {
        "available", "operational", "normal" -> Color(0xFF32CD32) to "运营中"
        "maintenance", "fault" -> Color(0xFFEF4444) to "维护中"
        else -> Color(0xFF9CA3AF) to "未知"
    }
    Surface(
        color = color,
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun BatterySlotCard(
    slot: BatterySlot,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, Color(0xFF1E90FF), RoundedCornerShape(8.dp))
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Position Label
                Text(
                    text = slot.position,
                    fontSize = 10.sp,
                    color = Color(0xFF9CA3AF),
                    modifier = Modifier.align(Alignment.Start)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Battery Icon
                Box {
                    Icon(
                        imageVector = Icons.Default.BatteryChargingFull,
                        contentDescription = null,
                        tint = getBatterySlotColor(slot.status),
                        modifier = Modifier.size(32.dp)
                    )
                    if (slot.status == BatterySlotStatus.FAULT) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier
                                .size(16.dp)
                                .offset(x = 12.dp, y = (-4).dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Status Info
                when (slot.status) {
                    BatterySlotStatus.FULL -> {
                        slot.health?.let { health ->
                            Text(
                                text = "${health}%",
                                fontSize = 10.sp,
                                color = getHealthColor(health)
                            )
                        }
                        slot.range?.let { range ->
                            Text(
                                text = "${range}km",
                                fontSize = 10.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }
                    BatterySlotStatus.CHARGING -> {
                        slot.remainingTime?.let { time ->
                            Text(
                                text = "${time}min",
                                fontSize = 10.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }
                    else -> {
                        // Empty or Fault - no additional info
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceInfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "服务信息",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "计费方式",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = "单次换电: ¥5.00",
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "月度套餐",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = "¥49/月 (无限次)",
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "电池兼容",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = "48V20Ah 规格电池",
                    fontSize = 14.sp,
                    color = Color(0xFF111827),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
            Text(
                text = description,
                fontSize = 14.sp,
                color = Color(0xFF6B7280)
            )
        }
    }
}

@Composable
fun BottomActionBar(
    station: Station,
    onScanCode: () -> Unit
) {
    val context = LocalContext.current
    
    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { NavigationHelper.navigateToStation(context, station) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = null,
                    tint = Color(0xFF1E90FF),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "一键导航",
                    color = Color(0xFF111827)
                )
            }
            
            Button(
                onClick = onScanCode,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E90FF)
                )
            ) {
                Text(
                    text = "扫码用电",
                    color = Color.White
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatterySlotDetailDialog(
    slot: BatterySlot,
    batteryDetail: BatteryDetail?,
    batteryDetailError: String?,
    onDismiss: () -> Unit,
    onSelect: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Handle bar
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(Color(0xFFD1D5DB), RoundedCornerShape(2.dp))
                        .align(Alignment.CenterHorizontally)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "仓位 ${slot.position} 详情",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                when (slot.status) {
                    BatterySlotStatus.FULL -> {
                        if (batteryDetail != null) {
                            FullBatterySlotDetails(slot = slot, batteryDetail = batteryDetail)
                        } else if (batteryDetailError != null) {
                            Text(
                                text = batteryDetailError,
                                fontSize = 14.sp,
                                color = Color(0xFFEF4444)
                            )
                        } else {
                            // 显示加载状态或默认信息
                            FullBatterySlotDetails(slot = slot, batteryDetail = null)
                        }
                    }
                    BatterySlotStatus.CHARGING -> {
                        if (batteryDetail != null) {
                            ChargingBatterySlotDetails(slot = slot, batteryDetail = batteryDetail)
                        } else if (batteryDetailError != null) {
                            Text(
                                text = batteryDetailError,
                                fontSize = 14.sp,
                                color = Color(0xFFEF4444)
                            )
                        } else {
                            // 显示加载状态或默认信息
                            ChargingBatterySlotDetails(slot = slot, batteryDetail = null)
                        }
                    }
                    else -> {
                        Text(
                            text = "该仓位当前不可用",
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
                
                if (slot.status == BatterySlotStatus.FULL || slot.status == BatterySlotStatus.CHARGING) {
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = onSelect,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1E90FF)
                        )
                    ) {
                        Text(
                            text = "选择此仓位",
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun FullBatterySlotDetails(slot: BatterySlot, batteryDetail: BatteryDetail?) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "电池状态",
                fontSize = 14.sp,
                color = Color(0xFF6B7280)
            )
            Surface(
                color = Color(0xFF1E90FF),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "满电可用",
                    fontSize = 12.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        
        // 显示从API获取的电池健康度
        val health = batteryDetail?.health ?: slot.health
        if (health != null) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "电池健康度",
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280)
                    )
                    Text(
                        text = "${health}%",
                        fontSize = 14.sp,
                        color = getHealthColor(health),
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = health / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = getHealthColor(health),
                    trackColor = Color(0xFFE5E7EB)
                )
            }
        }
        
        // 显示从API获取的预计里程
        val range = batteryDetail?.estimatedRange ?: slot.range
        if (range != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "预计可用里程",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = "约 ${range.toInt()} km",
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
        }
        
        // 显示从API获取的维护时间
        val lastMaintenanceDate = batteryDetail?.lastMaintenanceDate
        if (lastMaintenanceDate != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "最近维护时间",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = lastMaintenanceDate,
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
        }
        
        // 显示电池编码
        batteryDetail?.batteryCode?.let { batteryCode ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "电池类型",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = batteryCode,
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
        }
        
        // 显示电池循环次数
        batteryDetail?.let { detail ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "循环次数",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = "${detail.totalCycles} 次",
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
        }
        
        // 显示电池状态
        batteryDetail?.let { detail ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "电池状态",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = when (detail.status) {
                        "in_stock" -> "在库"
                        "in_use" -> "使用中"
                        "maintenance" -> "维护中"
                        "retired" -> "已退役"
                        else -> detail.status
                    },
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
        }
    }
}

@Composable
fun ChargingBatterySlotDetails(slot: BatterySlot, batteryDetail: BatteryDetail?) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "电池状态",
                fontSize = 14.sp,
                color = Color(0xFF6B7280)
            )
            Surface(
                color = Color(0xFFFFA500),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "充电中",
                    fontSize = 12.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        
        // 显示从API获取的剩余时间或默认的槽位信息
        val remainingTime = batteryDetail?.let { 
            // 可以根据电池信息计算充电时间，这里使用槽位的剩余时间作为后备
            slot.remainingTime
        } ?: slot.remainingTime
        
        if (remainingTime != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "预计充满时间",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = "剩余 $remainingTime 分钟",
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
        }
        
        // 显示从API获取的电池电量信息
        val batteryLevel = batteryDetail?.let { detail ->
            // 根据电池健康度估算电量百分比
            detail.currentHealthPercentage
        } ?: 75
        
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "当前电量",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = "$batteryLevel%",
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = batteryLevel / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = Color(0xFFFFA500),
                trackColor = Color(0xFFE5E7EB)
            )
        }
        
        // 显示电池类型（充电中状态）
        batteryDetail?.let { detail ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "电池类型",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = detail.batteryType,
                    fontSize = 14.sp,
                    color = Color(0xFF111827)
                )
            }
        }
        
        // 显示电池健康度（充电中状态）
        batteryDetail?.let { detail ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "电池健康度",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = "${detail.currentHealthPercentage}%",
                    fontSize = 14.sp,
                    color = getHealthColor(detail.currentHealthPercentage),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Helper functions
fun getBatterySlotColor(status: BatterySlotStatus): Color {
    return when (status) {
        BatterySlotStatus.FULL -> Color(0xFF32CD32)
        BatterySlotStatus.CHARGING -> Color(0xFFFFA500)
        BatterySlotStatus.EMPTY -> Color(0xFFD1D5DB)
        BatterySlotStatus.FAULT -> Color(0xFFEF4444)
    }
}

fun getHealthColor(health: Int): Color {
    return when {
        health >= 80 -> Color(0xFF32CD32)
        health >= 60 -> Color(0xFFFFA500)
        else -> Color(0xFFEF4444)
    }
}

fun formatDistance(meters: Int): String {
    return if (meters < 1000) {
        "${meters}m"
    } else {
        "${(meters / 1000.0).format(1)}km"
    }
}

fun Double.format(decimals: Int): String {
    return "%.${decimals}f".format(this)
}

