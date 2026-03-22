package com.example.chargelinkapp.ui.explore

import androidx.compose.foundation.background
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.chargelinkapp.data.model.BatteryPlan
import com.example.chargelinkapp.data.model.ChargePlan
import com.example.chargelinkapp.ui.viewmodel.PlanViewModel
import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.ComponentActivity
import android.content.Context
import android.content.ContextWrapper

/**
 * 扩展函数：从Context中安全获取Activity
 */
fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) {
            return context
        }
        context = context.baseContext
    }
    return null
}

@Composable
fun ExploreScreen(onNavigate: (String) -> Unit = {}, userId: Long? = null) {
    var currentTab by remember { mutableStateOf(ExploreTab.Guides) }
    var packageFilter by remember { mutableStateOf(PackageFilter.All) }
    var selectedGuide by remember { mutableStateOf<GuideItem?>(null) }
    
    // 获取当前Activity
    val context = LocalContext.current
    val activity = context.findActivity()

    // 如果有选中的攻略，显示详情页
    if (selectedGuide != null) {
        androidx.activity.compose.BackHandler {
            selectedGuide = null
        }
        GuideDetailScreen(
            guide = selectedGuide!!,
            onBack = { selectedGuide = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F7FB))
    ) {
        ExploreHeader()

        TabRow(
            selectedTabIndex = currentTab.ordinal,
            containerColor = Color.White,
            contentColor = Color(0xFF1F2937),
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[currentTab.ordinal])
                        .height(3.dp),
                    color = Color(0xFF1E90FF)
                )
            },
            divider = { HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp) }
        ) {
            ExploreTab.entries.forEach { tab ->
                Tab(
                    selected = currentTab == tab,
                    onClick = { currentTab = tab },
                    text = {
                        Text(
                            text = tab.label,
                            fontWeight = if (currentTab == tab) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (currentTab) {
            ExploreTab.Guides -> GuideList(onGuideClick = { selectedGuide = it })
            ExploreTab.Packages -> PackageList(
                filter = packageFilter,
                onFilterChange = { packageFilter = it },
                onNavigate = onNavigate,
                userId = userId,
                activity = activity
            )
        }
    }
}

@Composable
private fun ExploreHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Text(text = "探索", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "发现更多精彩内容", color = Color(0xFF6B7280))
    }
}

@Composable
private fun GuideList(onGuideClick: (GuideItem) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)) {
                Text(text = "骑行攻略", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "学习骑行技巧，享受安全出行",
                    color = Color(0xFF9CA3AF),
                    fontSize = 14.sp
                )
            }
        }
        items(guideData) { guide ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onGuideClick(guide) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        color = Color(guide.coverColor)
                    ) {
                        AsyncImage(
                            model = guide.imageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        OutlineBadge(text = guide.category)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = guide.title,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "${guide.views} 阅读", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PackageList(
    filter: PackageFilter,
    onFilterChange: (PackageFilter) -> Unit,
    onNavigate: (String) -> Unit,
    planViewModel: PlanViewModel = hiltViewModel(),
    userId: Long? = null,
    activity: Activity? = null
) {
    val uiState by planViewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var payErrorMessage by remember { mutableStateOf<String?>(null) }
    
    // 将筛选条件映射到API参数
    val planTypeApiParam = when (filter) {
        PackageFilter.All -> null
        PackageFilter.Charging -> "charge"
        PackageFilter.Swap -> "battery"
    }
    
    // 当筛选条件改变时，重新加载套餐
    LaunchedEffect(filter) {
        planViewModel.loadRecommendedPlans(planTypeApiParam)
    }
    
    // 将API返回的数据转换为UI需要的格式
    val packages: List<PackageItem> = remember(uiState.chargePlans, uiState.batteryPlans, filter) {
        val chargePackages = uiState.chargePlans.map { plan ->
            plan.toPackageItem()
        }
        val batteryPackages = uiState.batteryPlans.map { plan ->
            plan.toPackageItem()
        }
        chargePackages + batteryPackages
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)) {
                Text(text = "推荐套餐", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "选择适合你的套餐，享受更多优惠",
                    color = Color(0xFF9CA3AF),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        modifier = Modifier.weight(1f),
                        selected = filter == PackageFilter.All,
                        onClick = { onFilterChange(PackageFilter.All) },
                        label = { Text("全部套餐") },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1E90FF),
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        modifier = Modifier.weight(1f),
                        selected = filter == PackageFilter.Charging,
                        onClick = { onFilterChange(PackageFilter.Charging) },
                        label = { Text("⚡ 充电套餐") },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1E90FF),
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        modifier = Modifier.weight(1f),
                        selected = filter == PackageFilter.Swap,
                        onClick = { onFilterChange(PackageFilter.Swap) },
                        label = { Text("🔋 换电套餐") },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF32CD32),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
        // 显示加载状态
        if (uiState.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (uiState.error != null) {
            // 显示错误状态
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
            }
        } else if (packages.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暂无套餐",
                        color = Color(0xFF9CA3AF),
                        fontSize = 16.sp
                    )
                }
            }
        }
        
        items(packages, key = { it.name }) { pkg ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (pkg.popular) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .background(
                                    color = Color(0xFFEF4444),
                                    shape = RoundedCornerShape(bottomStart = 12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = "热门", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = pkg.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = pkg.description, color = Color(0xFF6B7280))
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "¥${pkg.price}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "¥${pkg.originalPrice}",
                            color = Color(0xFF9CA3AF),
                            fontSize = 14.sp,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRowChip(items = pkg.benefits)
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { 
                                if (userId == null) {
                                    // 如果用户未登录，跳转到登录页面或提示
                                    payErrorMessage = "请先登录"
                                } else {
                                    // 调用购买方法
                                    coroutineScope.launch {
                                        try {
                                            android.util.Log.d("ExploreScreen", "开始购买套餐: planId=${pkg.planId}, planType=${pkg.planType}")
                                            
                                            val payUrl = if (pkg.planType == "charge") {
                                                android.util.Log.d("ExploreScreen", "购买充电套餐")
                                                val response = planViewModel.purchaseChargePlan(userId, pkg.planId)
                                                if (response == null) {
                                                    android.util.Log.e("ExploreScreen", "购买充电套餐失败：服务器返回空响应")
                                                    payErrorMessage = "购买失败：服务器返回空响应"
                                                    return@launch
                                                }
                                                android.util.Log.d("ExploreScreen", "购买响应: subscriptionId=${response.subscription.subscriptionId}, paymentId=${response.payment.paymentId}")
                                                response.payUrl
                                            } else {
                                                android.util.Log.d("ExploreScreen", "购买换电套餐")
                                                val response = planViewModel.purchaseBatteryPlan(userId, pkg.planId)
                                                if (response == null) {
                                                    android.util.Log.e("ExploreScreen", "购买换电套餐失败：服务器返回空响应")
                                                    payErrorMessage = "购买失败：服务器返回空响应"
                                                    return@launch
                                                }
                                                android.util.Log.d("ExploreScreen", "购买响应: subscriptionId=${response.subscription.subscriptionId}, paymentId=${response.payment.paymentId}")
                                                response.payUrl
                                            }
                                            
                                            android.util.Log.d("ExploreScreen", "支付URL长度: ${payUrl.length}")
                                            android.util.Log.d("ExploreScreen", "支付URL: $payUrl")
                                            
                                            if (payUrl.isBlank()) {
                                                android.util.Log.e("ExploreScreen", "支付URL为空")
                                                payErrorMessage = "获取支付信息失败：支付URL为空"
                                                return@launch
                                            }
                                            
                                            if (activity == null) {
                                                android.util.Log.e("ExploreScreen", "Activity 不可用")
                                                payErrorMessage = "Activity 不可用"
                                                return@launch
                                            }
                                            
                                            // 使用Intent打开支付URL（H5支付）
                                            android.util.Log.d("ExploreScreen", "准备打开支付URL，Activity: ${activity.javaClass.simpleName}")
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(payUrl))
                                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                activity.startActivity(intent)
                                                android.util.Log.d("ExploreScreen", "✅ 已打开支付URL，正在跳转到浏览器...")
                                                // 提示用户支付成功后刷新
                                                payErrorMessage = "✅ 支付页面已打开！\n\n请在浏览器中完成支付。\n\n支付完成后，请返回应用并刷新套餐列表。"
                                            } catch (e: Exception) {
                                                android.util.Log.e("ExploreScreen", "打开支付URL异常", e)
                                                payErrorMessage = "打开支付页面失败: ${e.message}"
                                            }
                                        } catch (e: Exception) {
                                            android.util.Log.e("ExploreScreen", "购买异常", e)
                                            e.printStackTrace()
                                            payErrorMessage = "购买失败: ${e.message ?: "未知错误"}"
                                        }
                                    }
                                }
                            },
                        color = Color(0xFF1E90FF)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "立即购买", color = Color.White, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
    
    // 错误提示对话框
    payErrorMessage?.let { error ->
        AlertDialog(
            onDismissRequest = { payErrorMessage = null },
            title = { Text("提示") },
            text = { Text(error) },
            confirmButton = {
                Button(onClick = { payErrorMessage = null }) {
                    Text("确定")
                }
            }
        )
    }
}

@Composable
private fun OutlineBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
        color = Color.Transparent
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 12.sp,
            color = Color(0xFF6B7280)
        )
    }
}

@Composable
private fun FlowRowChip(items: List<String>) {
    Column {
        val rows = items.chunked(3)
        rows.forEachIndexed { index, chunk ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                chunk.forEach { text ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        color = Color(0xFFF9FAFB)
                    ) {
                        Text(
                            text = "✓ $text",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = Color(0xFF374151)
                        )
                    }
                }
            }
            if (index != rows.lastIndex) {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

// GuideItem is defined in GuideData.kt

private data class PackageItem(
    val name: String,
    val description: String,
    val price: Int,
    val originalPrice: Int,
    val benefits: List<String>,
    val type: PackageFilter,
    val popular: Boolean,
    val planId: Long, // 套餐ID，用于购买
    val planType: String // 套餐类型："charge" 或 "battery"
)

private enum class ExploreTab(val label: String) { Guides("骑行攻略"), Packages("推荐套餐") }

private enum class PackageFilter { All, Charging, Swap }

/**
 * 将ChargePlan转换为PackageItem
 */
private fun ChargePlan.toPackageItem(): PackageItem {
    // 生成优惠标签（简化处理，实际可以根据业务逻辑生成）
    val benefits = mutableListOf<String>()
    if (durationDays > 0) {
        benefits.add("${durationDays}天有效")
    }
    benefits.add("无限次充电")
    
    // 计算原价（简化处理，假设原价是现价的1.5倍）
    val originalPrice = (price * 1.5).toInt()
    
    return PackageItem(
        name = planName,
        description = description ?: "充电套餐",
        price = price.toInt(),
        originalPrice = originalPrice,
        benefits = benefits,
        type = PackageFilter.Charging,
        popular = false, // 可以根据业务逻辑判断是否热门
        planId = planId,
        planType = "charge"
    )
}

/**
 * 将BatteryPlan转换为PackageItem
 */
private fun BatteryPlan.toPackageItem(): PackageItem {
    // 生成优惠标签
    val benefits = mutableListOf<String>()
    if (durationDays > 0) {
        benefits.add("${durationDays}天有效")
    }
    if (maxSwaps != null && maxSwaps > 0) {
        benefits.add("最多${maxSwaps}次换电")
    } else {
        benefits.add("无限次换电")
    }
    
    // 计算原价（简化处理，假设原价是现价的1.5倍）
    val originalPrice = (price * 1.5).toInt()
    
    return PackageItem(
        name = planName,
        description = description ?: "换电套餐",
        price = price.toInt(),
        originalPrice = originalPrice,
        benefits = benefits,
        type = PackageFilter.Swap,
        popular = false, // 可以根据业务逻辑判断是否热门
        planId = planId,
        planType = "battery"
    )
}

