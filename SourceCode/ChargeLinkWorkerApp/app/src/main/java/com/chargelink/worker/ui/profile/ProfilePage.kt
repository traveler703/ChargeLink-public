package com.chargelink.worker.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.chargelink.worker.R
import com.chargelink.worker.data.models.MaintenanceRecord
import com.chargelink.worker.data.models.UserProfile
import com.chargelink.worker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilePage(
    profile: UserProfile,
    maintenanceRecords: List<MaintenanceRecord>,
    workOrders: List<com.chargelink.worker.data.models.WorkOrder>,
    isLoggedIn: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    loginSuccess: Boolean,
    onLogin: (String, String) -> Unit,
    onProfileUpdate: (UserProfile) -> Unit,
    onUpdatePassword: (String) -> Unit,
    onClearLoginSuccess: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var selectedMonth by remember { mutableStateOf("2025-10") }
    var showLoginDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var loginPhone by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // 处理登录成功状态
    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            showLoginDialog = false
            loginPhone = ""
            loginPassword = ""
            onClearLoginSuccess()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 头部
        Text(
            text = stringResource(R.string.profile),
            style = MaterialTheme.typography.titleLarge
        )

        // 登录状态 / 个人信息卡片
        if (isLoggedIn) {
            ProfileInfoCard(
                profile = profile,
                onEditClick = { showEditDialog = true },
                onLogoutClick = { showLogoutDialog = true }
            )
        } else {
            LoginPromptCard(
                isLoading = isLoading,
                errorMessage = errorMessage,
                loginSuccess = loginSuccess,
                onClickLogin = { showLoginDialog = true }
            )
        }

        // 维修历史
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showHistoryDialog = true },
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(Blue100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = Blue600,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "维修历史",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "查看按月维修记录",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray500
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Gray400
                )
            }
        }
    }

    // 编辑个人信息对话框
    if (showEditDialog && isLoggedIn) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { updatedProfile ->
                onProfileUpdate(updatedProfile)
                showEditDialog = false
            },
            onUpdatePassword = { newPassword ->
                onUpdatePassword(newPassword)
            }
        )
    }

    // 登录对话框
    if (showLoginDialog) {
        AlertDialog(
            onDismissRequest = { if (!isLoading) showLoginDialog = false },
            title = { Text("运维人员登录") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = loginPhone,
                        onValueChange = { loginPhone = it },
                        label = { Text("手机号") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it },
                        label = { Text("密码") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            color = Red600,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isLoading && loginPhone.isNotBlank() && loginPassword.isNotBlank(),
                    onClick = {
                        onLogin(loginPhone, loginPassword)
                    }
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("登录")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isLoading,
                    onClick = { showLoginDialog = false }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // 维修历史对话框
    if (showHistoryDialog && isLoggedIn) {
        MaintenanceHistoryDialog(
            workOrders = workOrders,
            selectedMonth = selectedMonth,
            onSelectedMonthChange = { selectedMonth = it },
            onDismiss = { showHistoryDialog = false }
        )
    }

    // 退出登录确认对话框
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text("确认退出")
            },
            text = {
                Text("确定要退出登录吗？退出后需要重新登录才能查看工单信息。")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("退出", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun ProfileInfoCard(
    profile: UserProfile,
    onEditClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Orange100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Orange600,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "员工编号: ${profile.employeeId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray500
                        )
                    }
                }
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit)
                    )
                }
            }

            Divider()

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = Gray600,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = profile.phone,
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray600
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = Gray600,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "入职时间: ${if (profile.joinDate.length >= 10) profile.joinDate.substring(0, 10) else profile.joinDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray600
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 退出登录按钮
            OutlinedButton(
                onClick = onLogoutClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Red600
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("退出登录")
            }
        }
    }
}

@Composable
private fun LoginPromptCard(
    isLoading: Boolean,
    errorMessage: String?,
    loginSuccess: Boolean,
    onClickLogin: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(if (loginSuccess) Green100 else Blue100),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (loginSuccess) Icons.Default.CheckCircle else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (loginSuccess) Green600 else Blue600,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Column {
                    Text(
                        text = if (loginSuccess) "登录成功" else "未登录",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (loginSuccess) Green600 else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (loginSuccess) "正在加载个人数据..." else "登录后可查看个人信息和维修统计",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (loginSuccess) Green600 else Gray500
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = Red600,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (!loginSuccess) {
                Button(
                    onClick = onClickLogin,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("登录运维账号")
                }
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit,
    onUpdatePassword: (String) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var phone by remember { mutableStateOf(profile.phone) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.edit_profile))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("姓名") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("电话") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { showPasswordDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("修改密码")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(profile.copy(name = name, phone = phone))
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )

    // 修改密码弹窗
    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onConfirm = { newPassword ->
                onUpdatePassword(newPassword)
                showPasswordDialog = false
            }
        )
    }
}

@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("修改密码")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        passwordError = null
                    },
                    label = { Text("新密码") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        passwordError = null
                    },
                    label = { Text("确认新密码") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                if (passwordError != null) {
                    Text(
                        text = passwordError!!,
                        color = Red600,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        newPassword.isBlank() -> {
                            passwordError = "密码不能为空"
                        }
                        newPassword.length < 4 -> {
                            passwordError = "密码长度至少4位"
                        }
                        newPassword != confirmPassword -> {
                            passwordError = "两次输入的密码不一致"
                        }
                        else -> {
                            onConfirm(newPassword)
                        }
                    }
                },
                enabled = newPassword.isNotBlank() && confirmPassword.isNotBlank()
            ) {
                Text("确认")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaintenanceHistoryDialog(
    workOrders: List<com.chargelink.worker.data.models.WorkOrder>,
    selectedMonth: String,
    onSelectedMonthChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // 筛选已处理的工单（status为SUCCESS）
    val completedOrders = workOrders.filter { 
        it.status == com.chargelink.worker.data.models.WorkOrderStatus.SUCCESS 
    }
    
    // 按月份筛选工单（根据lastUpdated字段，已完成工单使用lastUpdated，未完成的用createdAt）
    val monthOrders = completedOrders.filter { order ->
        val dateTime = order.lastUpdated ?: order.createdAt
        if (dateTime.isNotBlank()) {
            try {
                // 处理格式：2025-12-05T15:53:05 或 2025-12-05 15:53:05
                val dateStr = dateTime.replace("T", " ").substring(0, 7) // 提取年月部分 "YYYY-MM"
                dateStr == selectedMonth
            } catch (e: Exception) {
                false
            }
        } else {
            false
        }
    }
    
    // 生成可选的月份列表（从当前月份往前推12个月）
    val availableMonths = remember {
        val months = mutableListOf<String>()
        val calendar = java.util.Calendar.getInstance()
        for (i in 0..11) {
            val year = calendar.get(java.util.Calendar.YEAR)
            val month = calendar.get(java.util.Calendar.MONTH) + 1 - i
            var actualYear = year
            var actualMonth = month
            if (actualMonth <= 0) {
                actualMonth += 12
                actualYear -= 1
            }
            months.add("$actualYear-${actualMonth.toString().padStart(2, '0')}")
        }
        months
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("维修历史")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 月份选择
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "选择月份:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        FilterChip(
                            selected = false,
                            onClick = { expanded = true },
                            label = { Text(selectedMonth) }
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            availableMonths.forEach { month ->
                                DropdownMenuItem(
                                    text = { Text(month) },
                                    onClick = {
                                        onSelectedMonthChange(month)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // 统计摘要
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Gray50)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "已完成工单",
                            style = MaterialTheme.typography.labelSmall,
                            color = Gray500
                        )
                        Text(
                            text = "${monthOrders.size} 个工单",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                // 工单列表
                Text(
                    text = "工单记录",
                    style = MaterialTheme.typography.titleMedium
                )

                if (monthOrders.isEmpty()) {
                    Text(
                        text = "该月暂无已处理的工单",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray500
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        monthOrders.forEach { order ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Gray50)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = order.title,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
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
                                        Text(
                                            text = order.stationName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Gray600
                                        )
                                    }
                                    Text(
                                        text = "故障描述: ${order.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Gray600
                                    )
                                    if (order.partsRequest != null && order.partsRequest.isNotBlank()) {
                                        Text(
                                            text = "维修反馈: ${order.partsRequest}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Gray700
                                        )
                                    }
                                    Text(
                                        text = "完成时间: ${order.lastUpdated ?: order.createdAt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Gray500
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭")
            }
        }
    )
}

