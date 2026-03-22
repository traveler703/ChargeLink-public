package com.example.chargelinkapp.ui.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.chargelinkapp.ui.viewmodel.SubmitState
import com.example.chargelinkapp.ui.viewmodel.FeedbackViewModel
import android.net.Uri
import android.widget.Toast
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import androidx.core.content.FileProvider

@Composable
fun OrderFeedbackDialog(
    order: OrderDetailUi,
    userId: Long,
    onDismiss: () -> Unit,
    onSubmit: (feedbackType: String, description: String, contactInfo: String, imageUrls: String?) -> Unit,
    submitState: SubmitState,
    defaultContactInfo: String? = null,
    feedbackViewModel: FeedbackViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var selectedType by remember { mutableStateOf("malfunction") }
    var description by remember { mutableStateOf("") }
    var contactInfo by remember(defaultContactInfo) { mutableStateOf(defaultContactInfo ?: "") }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var uploadingImages by remember { mutableStateOf(false) }
    
    // 图片选择器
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
    
    val feedbackTypes = listOf(
        "malfunction" to "设备故障",
        "complaint" to "服务投诉",
        "suggestion" to "建议反馈",
        "other" to "其他问题"
    )
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                Text(
                    text = "订单反馈",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = "订单编号: ${order.orderNo}",
                    color = Color(0xFF6B7280),
                    fontSize = 14.sp
                )
                
                Text(
                    text = "站点: ${order.stationName}",
                    color = Color(0xFF6B7280),
                    fontSize = 14.sp
                )
                
                Text(
                    text = "反馈类型",
                    fontWeight = FontWeight.Medium
                )
                
                feedbackTypes.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedType = value },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedType == value,
                            onClick = { selectedType = value }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label)
                    }
                }
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    label = { Text("问题描述") },
                    placeholder = { Text("请详细描述您遇到的问题...") }
                )

                OutlinedTextField(
                    value = contactInfo,
                    onValueChange = { contactInfo = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("联系电话") },
                    placeholder = { Text("请输入您的联系电话，方便我们与您联系") }
                )
                
                // 图片选择区域
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("相关图片（最多3张）", fontSize = 14.sp, color = Color(0xFF6B7280), fontWeight = FontWeight.Medium)
                        // 测试按钮：生成测试图片（仅用于开发测试）
                        TextButton(
                            onClick = {
                                try {
                                    val testImageUri = createTestImage(context)
                                    if (testImageUri != null && selectedImageUris.size < 3) {
                                        selectedImageUris = selectedImageUris + testImageUri
                                        Toast.makeText(context, "已添加测试图片", Toast.LENGTH_SHORT).show()
                                    } else if (selectedImageUris.size >= 3) {
                                        Toast.makeText(context, "最多只能选择3张图片", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "生成测试图片失败: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.padding(0.dp)
                        ) {
                            Text("生成测试图片", fontSize = 12.sp, color = Color(0xFF1E90FF))
                        }
                    }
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
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color.Red)
                                        .clickable {
                                            selectedImageUris = selectedImageUris.filterIndexed { i, _ -> i != index }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "删除图片",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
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
                } // 结束可滚动内容区域
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 底部按钮固定在底部
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        enabled = submitState !is SubmitState.Loading && !uploadingImages
                    ) {
                        Text("取消")
                    }
                    
                    Button(
                        onClick = {
                            if (description.isNotBlank()) {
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
                                    onSubmit(selectedType, description, contactInfo, imageUrls)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        enabled = description.isNotBlank() && submitState !is SubmitState.Loading && !uploadingImages
                    ) {
                        if (submitState is SubmitState.Loading || uploadingImages) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("提交")
                        }
                    }
                }
            }
        }
    }
}

// 创建测试图片的辅助函数（仅用于开发测试）
private fun createTestImage(context: android.content.Context): Uri? {
    return try {
        // 创建一个简单的测试图片
        val bitmap = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // 填充背景色
        canvas.drawColor(AndroidColor.parseColor("#E3F2FD"))
        
        // 绘制一些测试图形
        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.FILL
        }
        
        // 绘制一个圆形
        paint.color = AndroidColor.parseColor("#2196F3")
        canvas.drawCircle(200f, 200f, 150f, paint)
        
        // 绘制文字
        paint.color = AndroidColor.WHITE
        paint.textSize = 80f
        paint.textAlign = Paint.Align.CENTER
        val text = "TEST"
        val yPos = (canvas.height / 2 - (paint.descent() + paint.ascent()) / 2).toFloat()
        canvas.drawText(text, 200f, yPos, paint)
        
        // 保存到临时文件
        val tempFile = File(context.cacheDir, "test_image_${System.currentTimeMillis()}.jpg")
        FileOutputStream(tempFile).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
        }
        
        // 返回文件URI（使用FileProvider）
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
    } catch (e: Exception) {
        android.util.Log.e("OrderFeedbackDialog", "创建测试图片失败", e)
        null
    }
}