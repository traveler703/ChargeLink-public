package com.example.chargelinkapp.ui.mine

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.chargelinkapp.R
import com.example.chargelinkapp.data.model.UserDto
import com.example.chargelinkapp.ui.viewmodel.UserViewModel
import com.example.chargelinkapp.ui.viewmodel.UserState
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest

@Composable
fun MineScreen(
    onNavigate: (String) -> Unit = {},
    userViewModel: UserViewModel = hiltViewModel()
) {
    val userState by userViewModel.userState.collectAsState()
    val scrollState = rememberScrollState()

    // 页面加载时获取用户信息
    LaunchedEffect(Unit) {
        userViewModel.refreshUserInfo()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F7FB))
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp)
    ) {
        val currentState = userState
        when (currentState) {
            is UserState.Loading -> {
                ProfileHeaderLoading()
            }
            is UserState.Success -> {
                ProfileHeader(
                    user = currentState.user,
                    onNavigate = onNavigate
                )
            }
            is UserState.Error -> {
                ProfileHeaderError(
                    errorMessage = currentState.message,
                    onRetry = { userViewModel.refreshUserInfo() }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        MineSection(
            title = "我的资产",
            items = listOf(
                MineMenuItem(R.drawable.ic_package, "我的套餐", Color(0xFF32CD32), "package")
            ),
            onNavigate = onNavigate
        )
        MineSection(
            title = "我的记录",
            items = listOf(
                MineMenuItem(R.drawable.ic_order, "我的订单", Color(0xFF1E90FF), "orders"),
                // 暂时禁用故障上报功能
                // MineMenuItem(R.drawable.ic_report, "故障上报", Color(0xFFEF4444), "faultReport")
            ),
            onNavigate = onNavigate
        )
        MineSection(
            title = "设置",
            items = listOf(
                MineMenuItem(R.drawable.ic_setting, "设置", Color(0xFF6B7280), "settings"),
                MineMenuItem(R.drawable.ic_info, "关于我们", Color(0xFF6B7280), "about"),
                MineMenuItem(R.drawable.ic_headphones, "客服中心", Color(0xFF32CD32), "helpCenter")
            ),
            onNavigate = onNavigate
        )
    }
}

@Composable
private fun ProfileHeader(
    user: UserDto,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1E90FF), Color(0xFF4AA9FF))
                )
            )
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 用户头像
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (!user.avatarUrl.isNullOrEmpty()) {
                    // 构建完整的图片URL（如果是相对路径）
                    val fullImageUrl = if (user.avatarUrl!!.startsWith("http")) {
                        user.avatarUrl!!
                    } else {
                        // 在Android模拟器上使用 10.0.2.2 访问宿主机的 localhost
                        "http://10.0.2.2:8080${user.avatarUrl}"
                    }

                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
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
                            println("DEBUG: Failed to load avatar from: $fullImageUrl")
                            // 头像加载失败时显示默认头像
                            Surface(
                                modifier = Modifier.size(76.dp),
                                shape = CircleShape,
                                color = Color(0xFF32CD32)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = user.name?.firstOrNull()?.toString() ?: "用",
                                        fontSize = 32.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        contentDescription = "用户头像",
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                    )
                } else {
                    // 默认头像
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = CircleShape,
                        color = Color(0xFF32CD32)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = user.name?.firstOrNull()?.toString() ?: "用",
                                fontSize = 32.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 用户信息
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = user.name ?: "未设置昵称",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = user.phone?.let { "${it.take(3)}****${it.takeLast(4)}" } ?: "未绑定手机",
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "积分: ${user.currentPoints?.toInt() ?: 0}",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
            }

            // 编辑按钮
            IconButton(onClick = { onNavigate("editProfile") }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_edit),
                    contentDescription = "编辑资料",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun ProfileHeaderLoading() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1E90FF), Color(0xFF4AA9FF))
                )
            )
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = "加载中...",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "正在获取用户信息",
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun ProfileHeaderError(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1E90FF), Color(0xFF4AA9FF))
                )
            )
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⚠",
                    fontSize = 32.sp,
                    color = Color.White
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = "加载失败",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = errorMessage,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun MineSection(
    title: String,
    items: List<MineMenuItem>,
    onNavigate: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            color = Color(0xFF9CA3AF)
        )
        items.forEachIndexed { index, item ->
            MineMenuRow(item = item, showDivider = index != items.lastIndex) {
                item.action?.let(onNavigate)
            }
        }
    }
}

@Composable
private fun MineMenuRow(
    item: MineMenuItem,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = item.color.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.label,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(text = item.label, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_right),
                contentDescription = null,
                tint = Color(0xFFB0B8C5)
            )
        }
        if (showDivider) {
            androidx.compose.material3.Divider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = Color(0xFFF1F5F9)
            )
        }
    }
}

private data class MineMenuItem(
    val iconRes: Int,
    val label: String,
    val color: Color,
    val action: String?
)
