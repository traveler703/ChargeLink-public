package com.example.chargelinkapp.ui.mine

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.chargelinkapp.ui.orders.OrdersTabScreen
import com.example.chargelinkapp.ui.viewmodel.FeedbackViewModel
import com.example.chargelinkapp.ui.viewmodel.SubmitState
import com.example.chargelinkapp.ui.viewmodel.FeedbacksState
import com.example.chargelinkapp.ui.viewmodel.UserViewModel
import com.example.chargelinkapp.ui.viewmodel.UserState
import com.example.chargelinkapp.ui.viewmodel.UpdateState
import com.example.chargelinkapp.ui.viewmodel.SubscriptionViewModel
import com.example.chargelinkapp.data.model.UserDto
import com.example.chargelinkapp.data.model.Subscription
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.chargelinkapp.ui.viewmodel.PlanViewModel
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import android.content.Context
import android.content.ContextWrapper
import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import java.io.File
import java.io.FileOutputStream

private val PageBackground = Color(0xFFF5F7FB)



    @Composable
    fun PackageScreen(
        onBack: () -> Unit,
        userId: Long,
        subscriptionViewModel: SubscriptionViewModel = hiltViewModel(),
        planViewModel: PlanViewModel = hiltViewModel()
    ) {
        val uiState by subscriptionViewModel.uiState.collectAsState()
        
        LaunchedEffect(Unit) {
            subscriptionViewModel.loadActiveSubscriptions()
        }
        
        DetailScaffold(title = "套餐与会员", onBack = onBack) { inner ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBackground)
                    .padding(inner),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item { MembershipBanner() }
                item { SectionSpacer() }
                item { 
                    MyPackagesSection(
                        subscriptions = uiState.subscriptions,
                        isLoading = uiState.isLoading,
                        error = uiState.error
                    ) 
                }
                item { SectionSpacer() }
                item { RecommendedPackagesSection(planViewModel, userId) }
                item { SectionSpacer() }
                item { MemberBenefitsSection() }
            }
        }
    }

    @Composable
    private fun MembershipBanner() {
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFFC0C0C0), Color(0xFFE8E8E8))
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("白银会员", fontWeight = FontWeight.SemiBold)
                        // 移除积分显示
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "享受专属会员特权", color = Color(0xFF4B5563))
                }
            }
        }
    }

    @Composable
    private fun MyPackagesSection(
        subscriptions: List<Subscription>,
        isLoading: Boolean,
        error: String?
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionTitle("我的套餐")
            Spacer(modifier = Modifier.height(8.dp))
            
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                error != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "加载失败：$error",
                            color = Color(0xFFEF4444),
                            fontSize = 14.sp
                        )
                    }
                }
                subscriptions.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无套餐",
                            color = Color(0xFF9CA3AF),
                            fontSize = 14.sp
                        )
                    }
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        subscriptions.forEach { subscription ->
                            SubscriptionCard(subscription = subscription)
                        }
                    }
                }
            }
        }
    }
    
    @Composable
    private fun SubscriptionCard(subscription: Subscription) {
        val isActive = isSubscriptionActive(subscription.endTime)
        val formattedEndTime = formatDateTime(subscription.endTime)
        val formattedStartTime = formatDateTime(subscription.startTime)
        
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        subscription.planName,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Surface(
                        color = if (isActive) Color(0xFF32CD32) else Color(0xFF9CA3AF),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = if (isActive) "使用中" else "已过期",
                            color = Color.White,
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 4.dp
                            ),
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "开始时间：$formattedStartTime",
                    color = Color(0xFF6B7280),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "有效期至：$formattedEndTime",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp
                )
            }
        }
    }
    
    private fun isSubscriptionActive(endTime: String): Boolean {
        return try {
            val formatter = DateTimeFormatter.ISO_DATE_TIME
            val endDateTime = LocalDateTime.parse(endTime, formatter)
            val now = LocalDateTime.now()
            endDateTime.isAfter(now)
        } catch (e: DateTimeParseException) {
            // 如果解析失败，尝试其他格式
            try {
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
                val endDateTime = LocalDateTime.parse(endTime, formatter)
                val now = LocalDateTime.now()
                endDateTime.isAfter(now)
            } catch (e2: Exception) {
                false
            }
        }
    }
    
    private fun formatDateTime(dateTimeString: String): String {
        return try {
            val formatter = DateTimeFormatter.ISO_DATE_TIME
            val dateTime = LocalDateTime.parse(dateTimeString, formatter)
            val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            dateTime.format(outputFormatter)
        } catch (e: DateTimeParseException) {
            try {
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
                val dateTime = LocalDateTime.parse(dateTimeString, formatter)
                val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                dateTime.format(outputFormatter)
            } catch (e2: Exception) {
                dateTimeString // 如果解析失败，返回原始字符串
            }
        }
    }

    data class OwnedPackage(
        val name: String,
        val type: String,
        val total: Int,
        val used: Int,
        val expire: String,
        val active: Boolean
    )

    @Composable
    private fun RecommendedPackagesSection(planViewModel: PlanViewModel, userId: Long) {
        val uiState by planViewModel.uiState.collectAsState()
        val coroutineScope = rememberCoroutineScope()
        val context = LocalContext.current
        val activity = context.findActivity()
        
        // 添加反馈消息状态
        var payMessage by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(Unit) {
            planViewModel.loadRecommendedPlans(null)
        }

        // 合并充电和换电套餐
        val packages = remember(uiState.chargePlans, uiState.batteryPlans) {
            // 这里为了简化，定义一个临时数据结构或直接使用 Pair
            // 此处我们将 ChargePlan 和 BatteryPlan 转换为统一的格式进行展示
            val list = mutableListOf<TempPackageItem>()
            uiState.chargePlans.forEach { 
                list.add(TempPackageItem(it.planName, it.description ?: "充电套餐", it.price.toInt(), (it.price * 1.5).toInt(), it.planId, "charge"))
            }
            uiState.batteryPlans.forEach { 
                list.add(TempPackageItem(it.planName, it.description ?: "换电套餐", it.price.toInt(), (it.price * 1.2).toInt(), it.planId, "battery"))
            }
            list
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionTitle("推荐套餐")
            Spacer(modifier = Modifier.height(8.dp))
            
            if (uiState.isLoading) {
                 Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                     CircularProgressIndicator()
                 }
            } else if (uiState.error != null) {
                // 显示加载错误
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "加载失败: ${uiState.error}",
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp
                    )
                }
            } else if (packages.isEmpty()) {
                // 显示空状态
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "暂无推荐套餐",
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(packages) { pkg ->
                        Card(
                            modifier = Modifier.width(240.dp),
                            shape = RoundedCornerShape(18.dp),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(pkg.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    pkg.desc,
                                    color = Color(0xFF6B7280),
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "¥${pkg.price}",
                                        color = Color(0xFFEF4444),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "¥${pkg.originalPrice}",
                                        color = Color(0xFF9CA3AF),
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            try {
                                                // 根据套餐类型分别购买
                                                val payUrl: String? = when (pkg.type) {
                                                    "charge" -> {
                                                        val resp = planViewModel.purchaseChargePlan(userId, pkg.id)
                                                        resp?.payUrl
                                                    }
                                                    "battery" -> {
                                                        val resp = planViewModel.purchaseBatteryPlan(userId, pkg.id)
                                                        resp?.payUrl
                                                    }
                                                    else -> null
                                                }
                                                
                                                if (payUrl.isNullOrBlank()) {
                                                    payMessage = "获取支付信息失败：支付URL为空"
                                                    return@launch
                                                }
                                                
                                                if (activity == null) {
                                                    payMessage = "无法打开支付页面"
                                                    return@launch
                                                }
                                                
                                                // 打开支付页面
                                                try {
                                                    val intent = android.content.Intent(
                                                        android.content.Intent.ACTION_VIEW,
                                                        android.net.Uri.parse(payUrl)
                                                    )
                                                    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    activity.startActivity(intent)
                                                    payMessage = "✅ 支付页面已打开！\n\n请在浏览器中完成支付。\n\n支付完成后，请返回应用并刷新套餐列表。"
                                                } catch (e: Exception) {
                                                    payMessage = "打开支付页面失败: ${e.message}"
                                                }
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                                payMessage = "购买失败: ${e.message ?: "未知错误"}"
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF1E90FF)
                                    )
                                ) {
                                    Text("立即购买")
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // 显示反馈对话框
        payMessage?.let { message ->
            AlertDialog(
                onDismissRequest = { payMessage = null },
                title = { Text("提示") },
                text = { Text(message) },
                confirmButton = {
                    Button(onClick = { payMessage = null }) {
                        Text("确定")
                    }
                }
            )
        }
    }

    private data class TempPackageItem(
        val name: String,
        val desc: String,
        val price: Int,
        val originalPrice: Int,
        val id: Long,
        val type: String
    )

    @Composable
    private fun MemberBenefitsSection() {
        val benefits = listOf(
            "专属折扣" to "享受充换电9折优惠",
            "优先客服" to "专属客服优先响应",
            "生日特权" to "生日月专属礼品"
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionTitle("会员特权")
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                benefits.chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowItems.forEach { (title, desc) ->
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(title, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(desc, color = Color(0xFF6B7280), fontSize = 12.sp)
                                }
                            }
                        }
                        if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }



    @Composable
    fun OrdersScreen(
        onBack: () -> Unit,
        userId: Long
    ) {
        Surface(color = PageBackground) {
            OrdersTabScreen(
                showTopBar = true,
                onBack = onBack,
                onNavigateHome = onBack,
                userId = userId
            )
        }
    }

    @Composable
    fun FaultReportScreen(
        onBack: () -> Unit,
        userId: Long = 8L, // 默认用户ID，实际应从UserSessionManager获取
        feedbackViewModel: FeedbackViewModel = hiltViewModel()
    ) {
        DetailScaffold(title = "故障上报", onBack = onBack) { inner ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBackground)
                    .padding(inner),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    FaultReportForm(
                        userId = userId,
                        feedbackViewModel = feedbackViewModel
                    )
                }
                item { SectionSpacer() }
                item {
                    FaultReportHistory(
                        userId = userId,
                        feedbackViewModel = feedbackViewModel
                    )
                }
            }
        }
    }

    @Composable
    private fun FaultReportForm(
        userId: Long,
        feedbackViewModel: FeedbackViewModel
    ) {
        val context = LocalContext.current
        val coroutineScope = rememberCoroutineScope()
        
        var station by remember { mutableStateOf("") }
        var faultType by remember { mutableStateOf("无法充电") }
        var desc by remember { mutableStateOf("") }
        var showSuccessDialog by remember { mutableStateOf(false) }
        
        // 图片选择相关状态
        var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
        var uploadingImages by remember { mutableStateOf(false) }
        
        val submitState by feedbackViewModel.submitState.collectAsState()
        val userSession by feedbackViewModel.userSession.collectAsState()
        val currentUserId = userSession?.userId
        val contactPhone = userSession?.phone
        val userStations by feedbackViewModel.userStations.collectAsState()
        val stationsLoading by feedbackViewModel.stationsLoading.collectAsState()
        
        // 图片选择器（支持多选）
        val imagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                if (selectedImageUris.size < 3) {
                    selectedImageUris = selectedImageUris + it
                } else {
                    Toast.makeText(context, "最多只能选择3张图片", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        // 加载用户反馈记录，同时获取历史订单中的站点
        LaunchedEffect(Unit) {
            feedbackViewModel.getUserFeedbacks(userId)
            feedbackViewModel.getUserStations(userId)
        }
        
        // 监听用户站点变化
        LaunchedEffect(userStations) {
            val stations: List<String> = userStations
            val loading = stationsLoading
            
            // 如果有可用站点，默认选择第一个
            if (stations.isNotEmpty() && station.isBlank()) {
                station = stations.first()
            }
        }
        
        // 监听提交状态
        LaunchedEffect(submitState) {
            when (val state = submitState) {
                is SubmitState.Success -> {
                    showSuccessDialog = true
                    // 重置表单
                    desc = ""
                    selectedImageUris = emptyList()
                    // 重置提交状态，避免重复弹窗
                    feedbackViewModel.resetSubmitState()
                }
                
                is SubmitState.Error -> {
                    Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                    feedbackViewModel.resetSubmitState()
                }
                
                else -> {}
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("上报故障", fontWeight = FontWeight.SemiBold)
                if (stationsLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                } else {
                    DropdownField(
                        label = "选择站点",
                        value = station,
                        options = userStations,
                        onValueChange = { station = it })
                }
                DropdownField(
                    label = "故障类型",
                    value = faultType,
                    options = faultOptions,
                    onValueChange = { faultType = it })
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    label = { Text("问题描述") }
                )
                
                // 图片选择区域
                Column {
                    Text("相关图片（最多3张）", fontSize = 14.sp, color = Color(0xFF6B7280))
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 显示已选择的图片
                        items(selectedImageUris.size) { index ->
                            Box(modifier = Modifier.size(80.dp)) {
                                AsyncImage(
                                    model = selectedImageUris[index],
                                    contentDescription = "已选择的图片",
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                // 删除按钮
                                IconButton(
                                    onClick = {
                                        selectedImageUris = selectedImageUris.filterIndexed { i, _ -> i != index }
                                    },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(24.dp)
                                        .background(Color.Red, CircleShape)
                                ) {
                                    Text("×", color = Color.White, fontSize = 16.sp)
                                }
                            }
                        }
                        // 添加图片按钮
                        if (selectedImageUris.size < 3) {
                            item {
                                Surface(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clickable {
                                            imagePickerLauncher.launch("image/*")
                                        },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    color = Color(0xFFF5F7FA)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text("+", fontSize = 24.sp, color = Color(0xFF9CA3AF))
                                        Text("添加", fontSize = 12.sp, color = Color(0xFF9CA3AF))
                                    }
                                }
                            }
                        }
                    }
                }
                
                Button(
                    onClick = {
                        val userId = currentUserId
                        if (userId == null) {
                            Toast.makeText(context, "请先登录后再提交", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        // 先上传图片，然后提交反馈
                        coroutineScope.launch {
                            uploadingImages = true
                            var imageUrls: String? = null
                            
                            if (selectedImageUris.isNotEmpty()) {
                                try {
                                    val uploadedUrls = mutableListOf<String>()
                                    for (uri in selectedImageUris) {
                                        // 将Uri转换为File
                                        val inputStream = context.contentResolver.openInputStream(uri)
                                        if (inputStream != null) {
                                            val tempFile = File(context.cacheDir, "feedback_image_${System.currentTimeMillis()}_${uploadedUrls.size}.jpg")
                                            FileOutputStream(tempFile).use { outputStream ->
                                                inputStream.copyTo(outputStream)
                                            }
                                            inputStream.close()
                                            
                                            // 上传图片
                                            val result = feedbackViewModel.uploadFeedbackImage(tempFile)
                                            result.fold(
                                                onSuccess = { url ->
                                                    uploadedUrls.add(url)
                                                },
                                                onFailure = { exception ->
                                                    Toast.makeText(context, "图片上传失败: ${exception.message}", Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                            
                                            // 删除临时文件
                                            tempFile.delete()
                                        }
                                    }
                                    
                                    if (uploadedUrls.isNotEmpty()) {
                                        imageUrls = uploadedUrls.joinToString(",")
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "图片处理失败: ${e.message}", Toast.LENGTH_SHORT).show()
                                } finally {
                                    uploadingImages = false
                                }
                            } else {
                                uploadingImages = false
                            }
                            
                            // 提交反馈
                            feedbackViewModel.submitFeedback(
                                userId = userId,
                                feedbackType = mapFaultTypeToFeedbackType(faultType),
                                title = faultType,
                                description = desc,
                                contactInfo = contactPhone,
                                imageUrls = imageUrls,
                                stationHint = station
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E90FF)),
                    enabled = (submitState !is SubmitState.Loading && !uploadingImages && currentUserId != null)
                ) {
                    if (submitState is SubmitState.Loading || uploadingImages) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("提交上报")
                    }
                }
            }
        }

        // 成功提示对话框
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                title = { Text("提交成功") },
                text = { Text("您的反馈已成功提交，我们会尽快处理并生成工单。") },
                confirmButton = {
                    Button(
                        onClick = { showSuccessDialog = false }
                    ) {
                        Text("确定")
                    }
                }
            )
        }
    }

    private fun mapFaultTypeToFeedbackType(faultType: String): String {
        return when (faultType) {
            "无法充电" -> "malfunction"
            "设备损坏" -> "malfunction"
            "充电异常" -> "malfunction"
            "扫码失败" -> "complaint"
            else -> "other"
        }
    }

    private val faultOptions = listOf("无法充电", "设备损坏", "充电异常", "扫码失败", "其他问题")

    @Composable
    private fun DropdownField(
        label: String,
        value: String,
        options: List<String>,
        onValueChange: (String) -> Unit
    ) {
        var expanded by remember { mutableStateOf(false) }
        Column {
            Text(label, color = Color(0xFF6B7280), fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                color = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(value)
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.rotate(90f)
                    )
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }

    @Composable
    private fun FaultReportHistory(
        userId: Long,
        feedbackViewModel: FeedbackViewModel
    ) {
        val feedbacks by feedbackViewModel.feedbacks.collectAsState()
        val feedbacksState by feedbackViewModel.feedbacksState.collectAsState()
        
        // 加载用户反馈记录
        LaunchedEffect(Unit) {
            feedbackViewModel.getUserFeedbacks(userId)
        }
        
        // 显示加载状态
        if (feedbacksState is FeedbacksState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }
        
        // 显示错误状态
        if (feedbacksState is FeedbacksState.Error) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "加载失败: ${(feedbacksState as FeedbacksState.Error).message}",
                    color = Color(0xFF9CA3AF)
                )
            }
            return
        }
        
        val reports = feedbacks.map { feedback ->
            FaultReportItem(
                title = feedback.title ?: "未知反馈",
                station = "站点信息", // 实际应从反馈中获取或通过订单ID查询
                desc = feedback.description ?: "",
                status = when (feedback.status) {
                    "pending" -> "待处理"
                    "processing" -> "处理中"
                    "resolved" -> "已解决"
                    else -> "未知"
                },
                time = feedback.createdTime ?: ""
            )
        }
        Column {
            SectionTitle("我的上报记录")
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                reports.forEach { report ->
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(report.title, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        report.station,
                                        color = Color(0xFF9CA3AF),
                                        fontSize = 12.sp
                                    )
                                }
                                Surface(
                                    color = if (report.status == "处理中") Color(0xFFFFA500) else Color(
                                        0xFF32CD32
                                    ),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        report.status,
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 4.dp
                                        ),
                                        color = Color.White,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(report.desc, color = Color(0xFF6B7280))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(report.time, color = Color(0xFFCBD5F5), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    data class FaultReportItem(
        val title: String,
        val station: String,
        val desc: String,
        val status: String,
        val time: String
    )

    @Composable
    fun SettingsScreen(onBack: () -> Unit) {
        val context = LocalContext.current
        var showLogoutDialog by remember { mutableStateOf(false) }
        
        DetailScaffold(title = "设置", onBack = onBack) { inner ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBackground)
                    .padding(inner),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(settingsGroups) { group ->
                    Column {
                        Text(
                            group.title,
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp, start = 8.dp)
                        )
                        Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
                            Column {
                                group.items.forEachIndexed { index, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(item.label)
                                        if (item.type == SettingItemType.Switch) {
                                            Switch(
                                                checked = item.state.value,
                                                onCheckedChange = { item.state.value = it },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = Color(0xFF1E90FF)
                                                )
                                            )
                                        } else {
                                            Text(
                                                text = item.value ?: "",
                                                color = Color(0xFF94A3B8),
                                                modifier = Modifier.padding(end = 4.dp)
                                            )
                                        }
                                    }
                                    if (index != group.items.lastIndex) HorizontalDivider(
                                        color = Color(
                                            0xFFF1F5F9
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("当前版本", color = Color(0xFF6B7280))
                                Text("v1.0.0")
                            }
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("检查更新", color = Color(0xFF6B7280))
                                Text("立即检查", color = Color(0xFF1E90FF))
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color(0xFFEF4444)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444))
                    ) {
                        Text("退出登录")
                    }
                }
            }
        }
        
        // 退出登录确认对话框
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("确认退出") },
                text = { Text("确定要退出当前账号吗？") },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutDialog = false
                            // 退出登录：重新启动应用到登录页面
                            val packageManager = context.packageManager
                            val intent = packageManager.getLaunchIntentForPackage(context.packageName)
                            intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            context.startActivity(intent)
                            // 结束当前Activity
                            (context as? Activity)?.finish()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text("确认退出")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showLogoutDialog = false }
                    ) {
                        Text("取消")
                    }
                }
            )
        }
    }

    data class SettingGroup(val title: String, val items: List<SettingItem>)
    data class SettingItem(
        val label: String,
        val type: SettingItemType,
        val value: String? = null,
        val state: MutableState<Boolean> = mutableStateOf(false)
    )

    enum class SettingItemType { Switch, Link }

    private val settingsGroups = listOf(
        SettingGroup(
            "通知设置",
            listOf(
                SettingItem("订单通知", SettingItemType.Switch, state = mutableStateOf(true)),
                SettingItem("优惠活动通知", SettingItemType.Switch, state = mutableStateOf(true)),
                SettingItem("系统消息", SettingItemType.Switch, state = mutableStateOf(false))
            )
        ),
        SettingGroup(
            "账号安全",
            listOf(
                SettingItem("修改密码", SettingItemType.Link),
                SettingItem("支付密码", SettingItemType.Link)
            )
        ),
        SettingGroup(
            "通用设置",
            listOf(
                SettingItem("语言设置", SettingItemType.Link, value = "简体中文"),
                SettingItem("夜间模式", SettingItemType.Switch, state = mutableStateOf(false)),
                SettingItem("帮助与反馈", SettingItemType.Link)
            )
        )
    )

    @Composable
    fun AboutScreen(onBack: () -> Unit) {
        DetailScaffold(title = "关于我们", onBack = onBack) { inner ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBackground)
                    .padding(inner)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("ChargeLink", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("版本 v1.0.0", color = Color(0xFF9CA3AF))
                        Text(
                            "我们致力于提供便捷的充换电服务体验，以上内容为演示信息。",
                            color = Color(0xFF6B7280)
                        )
                    }
                }
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("联系我们", fontWeight = FontWeight.SemiBold)
                        Text("客服热线：400-123-4567", color = Color(0xFF6B7280))
                        Text("服务时间：7×24小时", color = Color(0xFF6B7280))
                        Text("客服邮箱：support@ebike.com", color = Color(0xFF6B7280))
                    }
                }
            }
        }
    }

    @Composable
    fun HelpCenterScreen(onBack: () -> Unit) {
        DetailScaffold(title = "帮助中心", onBack = onBack) { inner ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBackground)
                    .padding(inner)
            ) {
                HelpSearchBar()
                HelpContent()
            }
        }
    }

    @Composable
    private fun HelpSearchBar() {
        var query by remember { mutableStateOf("") }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            placeholder = { Text("搜索问题...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
        )
    }

    @Composable
    private fun HelpContent() {
        val faqs = remember {
            listOf(
                FaqItem("如何开通会员？", "在“我的”页面点击“我的套餐”，选择适合的会员套餐购买。"),
                FaqItem("费用如何计算？", "充电费用=电量×单价，换电费用为固定价格。"),
                FaqItem("电子发票如何开具？", "订单完成后在订单详情页点击“申请发票”。")
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E90FF))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("在线客服", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(
                            "平均等待时间：2分钟",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
            item { SectionTitle("常见问题") }
            items(faqs) { faq -> FaqCard(faq) }
        }
    }

    data class FaqItem(val question: String, val answer: String)

    @Composable
    private fun FaqCard(faq: FaqItem) {
        var expanded by remember { mutableStateOf(false) }
        Card(
            shape = RoundedCornerShape(16.dp), modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        faq.question,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.rotate(if (expanded) -90f else 90f),
                        tint = Color(0xFF94A3B8)
                    )
                }
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Text(
                        text = faq.answer,
                        color = Color(0xFF6B7280),
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }

    @Composable
    fun EditProfileScreen(
        onBack: () -> Unit,
        userViewModel: UserViewModel = hiltViewModel()
    ) {
        val userState by userViewModel.userState.collectAsState()
        val updateState by userViewModel.updateState.collectAsState()

        // 用于存储表单数据的状态
        var currentNickname by remember { mutableStateOf("") }
        var currentEmail by remember { mutableStateOf("") }

        // 当进入编辑界面时重置更新状态
        LaunchedEffect(Unit) {
            userViewModel.resetUpdateState()
        }

        // 监听用户状态变化，更新表单数据
        LaunchedEffect(userState) {
            val currentState = userState
            when (currentState) {
                is UserState.Success -> {
                    currentNickname = currentState.user.name ?: ""
                    currentEmail = currentState.user.email ?: ""
                }
                else -> {}
            }
        }

        DetailScaffold(title = "编辑资料", onBack = onBack) { inner ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBackground)
                    .padding(inner)
            ) {
                val currentState = userState
                when (currentState) {
                    is UserState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is UserState.Success -> {
                        EditAvatarSection(user = currentState.user)
                        EditProfileForm(
                            user = currentState.user,
                            onNicknameChange = { currentNickname = it },
                            onEmailChange = { currentEmail = it }
                        )
                    }
                    is UserState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "加载失败",
                                    color = Color.Red,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentState.message,
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { userViewModel.refreshUserInfo() }
                                ) {
                                    Text("重试")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // 保存按钮
                val currentUpdateState = updateState
                when (currentUpdateState) {
                    is UpdateState.Loading -> {
                        Button(
                            onClick = { /* 保存中 */ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E90FF)),
                            enabled = false
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("保存中...")
                        }
                    }
                    is UpdateState.Error -> {
                        Column {
                            Button(
                                onClick = {
                                    // 重置状态并重新尝试保存
                                    userViewModel.resetUpdateState()
                                    saveUserProfile(userViewModel, currentNickname, currentEmail)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E90FF))
                            ) {
                                Text("重试保存")
                            }
                            Text(
                                text = currentUpdateState.message,
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                    is UpdateState.Success -> {
                        Column {
                            Button(
                                onClick = { onBack() }, // 保存成功后返回
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF32CD32))
                            ) {
                                Text("保存成功")
                            }
                        }
                    }
                    else -> {
                        Button(
                            onClick = {
                                saveUserProfile(userViewModel, currentNickname, currentEmail)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E90FF))
                        ) {
                            Text("保存修改")
                        }
                    }
                }
            }
        }
    }

    private fun saveUserProfile(
        userViewModel: UserViewModel,
        nickname: String,
        email: String
    ) {
        val currentUser = userViewModel.currentUser.value
        if (currentUser != null) {
            val originalName = currentUser.name ?: ""
            val originalEmail = currentUser.email ?: ""

            // 检查是否有变化
            val hasChanges = nickname != originalName || email != originalEmail

            if (hasChanges) {
                userViewModel.updateUserProfile(
                    nickname = if (nickname != originalName) nickname else null,
                    email = if (email != originalEmail) email else null,
                    avatarUrl = null
                )
            } else {
                // 没有变化，直接返回
                return
            }
        }
    }

    @Composable
    private fun EditAvatarSection(
        user: UserDto,
        userViewModel: UserViewModel = hiltViewModel()
    ) {
        val context = LocalContext.current
        var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
        val updateState by userViewModel.updateState.collectAsState()
        
        // 图片选择器
        val imagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                // 上传图片
                userViewModel.uploadAndUpdateAvatar(context, it)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF32CD32))
                    .clickable {
                        // 点击选择图片
                        imagePickerLauncher.launch("image/*")
                    },
                contentAlignment = Alignment.Center
            ) {
                // 显示选中的图片或现有头像
                val displayUri = selectedImageUri
                val avatarUrl = user.avatarUrl

                when {
                    displayUri != null -> {
                        // 显示刚选中的图片
                        AsyncImage(
                            model = displayUri,
                            contentDescription = "选中的头像",
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    !avatarUrl.isNullOrEmpty() -> {
                        // 显示现有头像
                        val fullImageUrl = if (avatarUrl.startsWith("http")) {
                            avatarUrl
                        } else {
                            // 在Android模拟器上使用 10.0.2.2 访问宿主机的 localhost
                            "http://10.0.2.2:8080$avatarUrl"
                        }

                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(fullImageUrl)
                                .crossfade(true)
                                .build(),
                            loading = {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            },
                            error = {
                                Text(
                                    text = user.name?.firstOrNull()?.toString() ?: "用",
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            contentDescription = "用户头像",
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                        )
                    }
                    else -> {
                        // 默认头像
                        Text(
                            text = user.name?.firstOrNull()?.toString() ?: "用",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                // 上传中显示加载指示器
                if (updateState is UpdateState.Loading) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = Color.White,
                            strokeWidth = 3.dp
                        )
                    }
                }
            }
            
            Text(
                "点击更换头像",
                color = Color(0xFF9CA3AF),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            // 显示上传状态
            when (val state = updateState) {
                is UpdateState.Error -> {
                    Text(
                        text = state.message,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                is UpdateState.Success -> {
                    if (selectedImageUri != null) {
                        Text(
                            text = "头像上传成功",
                            color = Color(0xFF32CD32),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                else -> {}
            }
        }
    }

    @Composable
    private fun EditProfileForm(
        user: UserDto,
        onNicknameChange: (String) -> Unit = {},
        onEmailChange: (String) -> Unit = {},
        userViewModel: UserViewModel = hiltViewModel()
    ) {
        var nickname by remember { mutableStateOf(user.name ?: "") }
        var email by remember { mutableStateOf(user.email ?: "") }
        val phone = user.phone?.let { "${it.take(3)}****${it.takeLast(4)}" } ?: "未绑定手机"

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nickname,
                onValueChange = {
                    nickname = it
                    onNicknameChange(it)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("昵称") },
                placeholder = { Text("请输入昵称") }
            )
            OutlinedTextField(
                value = phone,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("手机号") },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Color(0xFF6B7280),
                    disabledBorderColor = Color(0xFFE2E8F0),
                    disabledLabelColor = Color(0xFF9CA3AF),
                    disabledPlaceholderColor = Color(0xFF9CA3AF)
                )
            )
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    onEmailChange(it)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("邮箱") },
                placeholder = { Text("请输入邮箱地址") }
            )
        }
    }

    @Composable
    private fun SectionTitle(title: String) {
        Text(title, fontWeight = FontWeight.SemiBold)
    }

    @Composable
    private fun SectionSpacer() {
        Spacer(modifier = Modifier.height(16.dp))
    }

    @Composable
    private fun DetailScaffold(
        title: String,
        onBack: () -> Unit,
        content: @Composable (PaddingValues) -> Unit
    ) {
        Scaffold(
            topBar = {
                Surface(color = Color.White) {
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
                            text = title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            },
            containerColor = Color.White,
            content = content
        )
    }

    private fun Context.findActivity(): Activity? {
        var context = this
        while (context is ContextWrapper) {
            if (context is Activity) {
                return context
            }
            context = context.baseContext
        }
        return null
    }