package com.example.chargelinkapp.ui.recharge

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.Manifest
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.Result
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.RGBLuminanceSource
import androidx.lifecycle.LifecycleOwner
import androidx.compose.ui.platform.LocalLifecycleOwner

/**
 * 二维码扫描界面
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun QRScannerScreen(
    onScanResult: (String) -> Unit,
    onBack: () -> Unit
) {
    var isFlashlightOn by remember { mutableStateOf(false) }
    var showInputDialog by remember { mutableStateOf(false) }
    var inputDeviceId by remember { mutableStateOf("") }
    
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (cameraPermissionState.status !is PermissionStatus.Granted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("扫描二维码") },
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
            }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.Black)
        ) {
            // 摄像头预览区域（占满整个屏幕）
            if (cameraPermissionState.status is PermissionStatus.Granted) {
                CameraPreviewView(
                    onQRCodeScanned = { qrCode ->
                        onScanResult(qrCode)
                    }
                )
            } else {
                // 无相机权限时的占位提示
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "需要相机权限才能扫描二维码，请在系统设置中开启相机权限，或使用“输入设备编号”",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
            
            // 扫描框覆盖层
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 扫描线动画
                val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
                val scanOffset by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 260f, // 280dp扫描框内部的可移动距离
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1800, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scan_offset"
                )

                // 扫描框
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .border(2.dp, Color(0xFF1E90FF), RoundedCornerShape(12.dp))
                ) {
                    // 四个角的装饰
                    // 左上角
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .border(4.dp, Color(0xFF1E90FF), RoundedCornerShape(topStart = 12.dp))
                            .align(Alignment.TopStart)
                    )
                    // 右上角
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .border(4.dp, Color(0xFF1E90FF), RoundedCornerShape(topEnd = 12.dp))
                            .align(Alignment.TopEnd)
                    )
                    // 左下角
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .border(4.dp, Color(0xFF1E90FF), RoundedCornerShape(bottomStart = 12.dp))
                            .align(Alignment.BottomStart)
                    )
                    // 右下角
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .border(4.dp, Color(0xFF1E90FF), RoundedCornerShape(bottomEnd = 12.dp))
                            .align(Alignment.BottomEnd)
                    )
                    // 中间扫描线
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .offset(y = scanOffset.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x001E90FF),
                                        Color(0xFF1E90FF),
                                        Color(0x001E90FF)
                                    )
                                )
                            )
                    )
                }
                
                Spacer(modifier = Modifier.height(40.dp))
                
                Text(
                    text = "将二维码放入框内，即可自动扫描",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
            
            // 底部按钮区域
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 手电筒按钮
                Button(
                    onClick = { isFlashlightOn = !isFlashlightOn },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFlashlightOn) Color(0xFF1E90FF) else Color(0xFF374151)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = if (isFlashlightOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isFlashlightOn) "关闭手电筒" else "打开手电筒",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
                
                // 输入设备编号按钮
                Button(
                    onClick = { showInputDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E90FF)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "输入设备编号",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
    
    // 输入设备编号对话框
    if (showInputDialog) {
        AlertDialog(
            onDismissRequest = { showInputDialog = false },
            title = { Text("输入设备编号") },
            text = {
                OutlinedTextField(
                    value = inputDeviceId,
                    onValueChange = { inputDeviceId = it },
                    label = { Text("设备编号（如：CP0000000013）") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (inputDeviceId.isNotBlank()) {
                            onScanResult(inputDeviceId.trim())
                            showInputDialog = false
                        }
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInputDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
fun CameraPreviewView(
    onQRCodeScanned: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current
    var hasScanned by remember { mutableStateOf(false) }
    val reader = remember { MultiFormatReader() }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            hasScanned = false
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }

            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                // 预览用例
                val preview = androidx.camera.core.Preview.Builder()
                    .build()
                    .also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview
                    )
                } catch (exc: Exception) {
                    exc.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewViewRef = previewView
            previewView
        }
    )

    // 使用 PreviewView 的 bitmap 周期性识别二维码
    LaunchedEffect(previewViewRef, hasScanned) {
        val previewView = previewViewRef ?: return@LaunchedEffect
        while (!hasScanned) {
            val bitmap = previewView.bitmap
            if (bitmap != null) {
                try {
                    val width = bitmap.width
                    val height = bitmap.height
                    val pixels = IntArray(width * height)
                    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

                    val source = RGBLuminanceSource(width, height, pixels)
                    val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
                    val result: Result? = try {
                        reader.decodeWithState(binaryBitmap)
                    } finally {
                        reader.reset()
                    }

                    if (result != null && !result.text.isNullOrBlank()) {
                        hasScanned = true
                        onQRCodeScanned(result.text)
                        break
                    }
                } catch (_: Exception) {
                    // 解码失败忽略，继续下一帧
                }
            }
            kotlinx.coroutines.delay(300)
        }
    }
}

