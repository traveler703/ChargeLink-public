package com.example.chargelinkapp.util

import android.app.Activity
import android.util.Log
import android.os.Looper
import com.alipay.sdk.app.PayTask
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 支付宝支付工具类
 */
object AlipayUtil {
    
    private const val TAG = "AlipayUtil"
    
    /**
     * 调起支付宝支付
     * @param activity 当前Activity
     * @param orderInfo 支付订单字符串（从后端获取）
     * @param onResult 支付结果回调
     */
    suspend fun pay(
        activity: Activity,
        orderInfo: String,
        onResult: (PayResult) -> Unit
    ) {
        Log.d(TAG, "========== 开始调起支付宝支付 ==========")
        Log.d(TAG, "支付订单字符串长度: ${orderInfo.length}")
        Log.d(TAG, "支付订单字符串前200个字符: ${orderInfo.take(200)}...")
        Log.d(TAG, "订单字符串完整内容: $orderInfo")
        
        // 清理订单字符串（去除可能的HTML标签或空白字符）
        val cleanedOrderInfo = orderInfo.trim()
        if (cleanedOrderInfo != orderInfo) {
            Log.w(TAG, "订单字符串包含前后空白，已清理")
        }
        
        // 检查订单字符串格式并解析关键参数
        if (!cleanedOrderInfo.contains("app_id=") || !cleanedOrderInfo.contains("biz_content=")) {
            Log.e(TAG, "⚠️ 订单字符串格式可能不正确，缺少必要的参数")
            Log.e(TAG, "订单字符串应该包含 app_id= 和 biz_content= 参数")
        } else {
            Log.d(TAG, "✓ 订单字符串格式检查通过")
        }
        
        // 注意：订单参数解析已移到 withContext 块内，以便在整个支付流程中使用
        
        // 注意：不在这里检查支付宝App是否安装
        // 支付宝SDK的payV2方法内部会自动检测，如果未安装会返回相应的错误码
        // 这样可以避免包名变化导致的检测失败
        
        // PayTask.payV2 必须在主线程调用，且是同步方法
        // 使用 Dispatchers.Main 确保在主线程执行
        withContext(Dispatchers.Main) {
            try {
                Log.d(TAG, "当前线程: ${Thread.currentThread().name}")
                Log.d(TAG, "是否为主线程: ${Looper.getMainLooper().thread == Thread.currentThread()}")
                
                // 解析订单参数（在整个作用域内可用）
                val params = try {
                    cleanedOrderInfo.split("&").associate { part ->
                        val keyValue = part.split("=", limit = 2)
                        if (keyValue.size == 2) {
                            keyValue[0] to java.net.URLDecoder.decode(keyValue[1], "UTF-8")
                        } else {
                            keyValue[0] to ""
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "解析订单参数时出错: ${e.message}")
                    emptyMap<String, String>()
                }
                
                // 打印订单参数解析结果
                Log.d(TAG, "========== 订单参数解析 ==========")
                Log.d(TAG, "app_id: ${params["app_id"]}")
                Log.d(TAG, "method: ${params["method"]}")
                Log.d(TAG, "timestamp: ${params["timestamp"]}")
                Log.d(TAG, "sign_type: ${params["sign_type"]}")
                Log.d(TAG, "biz_content: ${params["biz_content"]?.take(200)}...")
                Log.d(TAG, "notify_url: ${params["notify_url"]}")
                Log.d(TAG, "return_url: ${params["return_url"]}")
                Log.d(TAG, "sign: ${params["sign"]?.take(50)}...")
                
                // 尝试从 biz_content 中解析订单号（与后端日志保持一致）
                try {
                    val bizContent = params["biz_content"] ?: ""
                    if (bizContent.contains("\"out_trade_no\"")) {
                        val outTradeNoMatch = Regex("\"out_trade_no\"\\s*:\\s*\"([^\"]+)\"").find(bizContent)
                        val outTradeNo = outTradeNoMatch?.groupValues?.get(1)
                        if (outTradeNo != null) {
                            Log.d(TAG, "订单号: $outTradeNo")
                        }
                    }
                    if (bizContent.contains("\"total_amount\"")) {
                        val amountMatch = Regex("\"total_amount\"\\s*:\\s*\"([^\"]+)\"").find(bizContent)
                        val amount = amountMatch?.groupValues?.get(1)
                        if (amount != null) {
                            Log.d(TAG, "订单金额: $amount 元")
                        }
                    }
                    if (bizContent.contains("\"subject\"")) {
                        val subjectMatch = Regex("\"subject\"\\s*:\\s*\"([^\"]+)\"").find(bizContent)
                        val subject = subjectMatch?.groupValues?.get(1)
                        if (subject != null) {
                            Log.d(TAG, "订单标题: $subject")
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "解析订单详情时出错: ${e.message}")
                }
                
                Log.d(TAG, "====================================")
                
                // 检查订单字符串中是否包含sign参数
                val hasSign = cleanedOrderInfo.contains("sign=")
                Log.d(TAG, "订单字符串是否包含sign参数: $hasSign")
                
                // 检查支付宝App是否安装（包括正式版和沙箱版）
                val alipayPackages = listOf(
                    "com.eg.android.AlipayGphone",  // 正式版支付宝
                    "com.alipay.sandbox"  // 沙箱版支付宝（可能的包名）
                )
                
                var alipayInstalled = false
                var installedPackageName = ""
                for (packageName in alipayPackages) {
                    try {
                        val packageManager = activity.packageManager
                        val packageInfo = packageManager.getPackageInfo(packageName, 0)
                        Log.d(TAG, "支付宝App已安装: $packageName, 版本: ${packageInfo.versionName}")
                        alipayInstalled = true
                        installedPackageName = packageName
                        break
                    } catch (e: Exception) {
                        // 继续检查下一个包名
                    }
                }
                
                if (!alipayInstalled) {
                    // 尝试查找所有可能的支付宝包名
                    try {
                        val packageManager = activity.packageManager
                        val packages = packageManager.getInstalledPackages(0)
                        val alipayPackagesFound = packages.filter { 
                            it.packageName.contains("alipay", ignoreCase = true) ||
                            it.packageName.contains("支付宝", ignoreCase = true)
                        }
                        if (alipayPackagesFound.isNotEmpty()) {
                            Log.d(TAG, "找到可能的支付宝App: ${alipayPackagesFound.map { "${it.packageName} (${it.versionName})" }}")
                            alipayInstalled = true
                            // 如果找到多个，使用第一个
                            if (alipayPackagesFound.isNotEmpty()) {
                                installedPackageName = alipayPackagesFound[0].packageName
                            }
                        } else {
                            Log.w(TAG, "⚠️ 未找到支付宝App，请确保已安装沙箱支付宝")
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "检查支付宝App时出错: ${e.message}")
                    }
                }
                
                // 判断是否为沙箱版支付宝
                // 沙箱支付宝的包名可能是：com.eg.android.AlipayGphoneRC 或其他变体
                val isSandboxAlipay = installedPackageName.contains("sandbox", ignoreCase = true) ||
                                     installedPackageName.contains("test", ignoreCase = true) ||
                                     installedPackageName.contains("rc", ignoreCase = true) ||
                                     installedPackageName.contains("dev", ignoreCase = true)
                
                Log.d(TAG, "支付宝App安装状态: $alipayInstalled")
                Log.d(TAG, "检测到的支付宝包名: $installedPackageName")
                Log.d(TAG, "判断是否为沙箱版支付宝: $isSandboxAlipay")
                
                // ⚠️ 重要警告：根据支付宝文档
                // 如果手机同时安装了正式版和沙箱版支付宝，默认可能唤起正式版
                // 此时由于生产环境的支付宝钱包支付沙箱数据会导致报错（4000错误）
                if (alipayInstalled && !isSandboxAlipay) {
                    Log.w(TAG, "⚠️⚠️⚠️ 重要警告 ⚠️⚠️⚠️")
                    Log.w(TAG, "检测到可能安装了正式版支付宝（包名: $installedPackageName）")
                    Log.w(TAG, "如果同时安装了正式版和沙箱版，默认可能唤起正式版")
                    Log.w(TAG, "这会导致沙箱订单在正式版支付宝中验证失败（返回4000错误）")
                    Log.w(TAG, "解决方案：")
                    Log.w(TAG, "   1. 卸载正式版支付宝，只保留沙箱版")
                    Log.w(TAG, "   2. 或者确保系统默认使用沙箱版支付宝")
                    Log.w(TAG, "   3. 或者查看支付页面背景是否是生产环境支付宝钱包页面进行判断")
                    Log.w(TAG, "⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️")
                }
                
                // 根据文档，需要在支付接口前调用方法切换沙箱环境
                // 如果不使用此方法，默认使用生产环境
                // 注意：在生产环境，必须将此代码注释
                // 我们通过 payV2 的第二个参数来设置沙箱环境
                Log.d(TAG, "准备设置沙箱环境模式（通过 payV2 的第二个参数）")
                
                Log.d(TAG, "创建 PayTask 实例")
                val payTask = PayTask(activity)
                
                Log.d(TAG, "准备调用 payV2 方法（主线程同步调用）")
                Log.d(TAG, "注意：payV2 会阻塞当前线程直到支付完成")
                Log.d(TAG, "订单字符串（用于payV2）: $cleanedOrderInfo")
                
                // 检查订单字符串中的关键参数
                val signIndex = cleanedOrderInfo.indexOf("sign=")
                if (signIndex >= 0) {
                    val signPart = cleanedOrderInfo.substring(signIndex)
                    val signValue = signPart.split("&").firstOrNull()?.substringAfter("=")
                    Log.d(TAG, "订单字符串中的签名（前100个字符）: ${signValue?.take(100)}...")
                    // 注意：订单字符串可能包含URL编码字符，这是正常的，必须保持原样使用
                    // 签名是基于URL编码版本计算的，解码会破坏签名
                    if (signValue?.contains("%") == true) {
                        Log.d(TAG, "✓ 签名包含URL编码字符（正常，将保持原样使用）")
                    }
                } else {
                    Log.e(TAG, "⚠️ 订单字符串中未找到sign参数！")
                }
                
                // 根据后端配置，订单字符串来自沙箱环境
                // 注意：订单字符串本身不包含网关地址，但根据后端配置应该是沙箱环境
                // 
                // 重要：根据支付宝文档，需要在支付接口前设置沙箱环境
                // payV2 方法的第二个参数为 true 表示使用沙箱环境
                // 注意：在生产环境，必须将此参数改为 false 或注释相关代码
                
                // ⚠️ 重要说明：
                // payV2 是同步方法，会阻塞当前线程直到支付完成
                // 如果支付界面弹出，用户操作完成后才会返回结果
                // 如果返回 4000，通常意味着支付界面已经弹出，但订单验证失败
                
                // 后端已优化订单生成方式（使用时间戳+UUID），并配置了沙箱环境
                // 参考：TestAlipayAppPaymentOrder.java 和 TestAlipayWebPaymentUrl.java
                var useSandbox = true  // 后端配置的是沙箱环境，必须使用沙箱支付宝App
                var result: Map<String, String>? = null
                
                // 检查设备时间（订单包含时间戳，时间不准确会导致验证失败）
                val currentTime = System.currentTimeMillis()
                val deviceTime = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(currentTime))
                Log.d(TAG, "设备当前时间: $deviceTime (${currentTime}ms)")
                
                // 从订单字符串中提取时间戳
                try {
                    val timestampParam = params["timestamp"] as? String
                    if (timestampParam != null) {
                        Log.d(TAG, "订单时间戳: $timestampParam")
                        // 解析订单时间戳
                        val orderTimeFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                        val timestampStr = timestampParam.replace("+", " ")
                        val orderTime = orderTimeFormat.parse(timestampStr)
                        if (orderTime != null) {
                            val timeDiff = Math.abs(currentTime - orderTime.time)
                            Log.d(TAG, "订单时间与设备时间差: ${timeDiff}ms (${timeDiff / 1000}秒)")
                            if (timeDiff > 300000) { // 5分钟
                                Log.w(TAG, "⚠️ 警告：订单时间与设备时间相差超过5分钟，可能导致验证失败")
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "解析订单时间戳时出错: ${e.message}")
                }
                
                Log.d(TAG, "========== 开始调起支付界面 ==========")
                Log.d(TAG, "⚠️ 重要：payV2 是同步方法，会阻塞线程直到支付完成")
                Log.d(TAG, "如果支付界面弹出，用户操作完成后才会返回结果")
                Log.d(TAG, "如果立即返回 4000，可能是订单验证失败，但界面可能已经弹出过")
                Log.d(TAG, "使用沙箱环境: $useSandbox")
                Log.d(TAG, "订单字符串长度: ${cleanedOrderInfo.length}")
                
                // 验证订单字符串完整性
                val requiredParams = listOf("app_id", "method", "biz_content", "sign", "sign_type", "timestamp", "version")
                val missingParams = requiredParams.filter { !cleanedOrderInfo.contains("$it=") }
                if (missingParams.isNotEmpty()) {
                    Log.e(TAG, "⚠️ 订单字符串缺少必要参数: $missingParams")
                } else {
                    Log.d(TAG, "✓ 订单字符串包含所有必要参数")
                }
                
                // 检查订单金额并给出建议
                try {
                    val bizContent = params["biz_content"] as? String ?: ""
                    val amountMatch = Regex("\"total_amount\"\\s*:\\s*\"([^\"]+)\"").find(bizContent)
                    val amount = amountMatch?.groupValues?.get(1)
                    if (amount != null) {
                        val amountValue = amount.toDoubleOrNull()
                        if (amountValue != null) {
                            if (amountValue > 10) {
                                Log.w(TAG, "⚠️ 当前订单金额: $amount 元")
                                Log.w(TAG, "沙箱环境建议使用小额测试（0.01元），大额可能不支持")
                                Log.w(TAG, "如果4000错误持续出现，请尝试将订单金额改为0.01元测试")
                            }
                        }
                    }
                } catch (e: Exception) {
                    // 忽略解析错误
                }
                
                try {
                    // ⚠️ 重要：根据支付宝文档，sdkExecute()返回的订单字符串已经是正确格式
                    // 签名是基于URL编码的版本计算的，因此不能解码，必须直接使用原始字符串
                    // 解码会破坏签名，导致4000错误（订单支付失败）
                    val finalOrderString = cleanedOrderInfo
                    
                    Log.d(TAG, "正在调用 payV2...（如果支付界面弹出，请完成支付操作）")
                    Log.d(TAG, "⚠️ 注意：使用原始订单字符串（未解码），保持签名有效性")
                    Log.d(TAG, "订单字符串长度: ${finalOrderString.length}")
                    Log.d(TAG, "订单字符串前100个字符: ${finalOrderString.take(100)}...")
                    val startTime = System.currentTimeMillis()
                    result = payTask.payV2(finalOrderString, useSandbox)
                    val endTime = System.currentTimeMillis()
                    val duration = endTime - startTime
                    
                    Log.d(TAG, "payV2 调用完成，耗时: ${duration}ms")
                    Log.d(TAG, "返回结果: resultStatus=${result["resultStatus"]}")
                    
                    // 如果耗时很短（< 1000ms）且返回 4000，可能是立即验证失败
                    if (duration < 1000 && result["resultStatus"] == "4000") {
                        Log.w(TAG, "⚠️ 支付界面可能没有正常弹出，或者立即验证失败")
                        Log.w(TAG, "建议检查：")
                        Log.w(TAG, "  1. 是否安装了沙箱支付宝 App")
                        Log.w(TAG, "  2. 是否使用沙箱测试账号登录")
                        Log.w(TAG, "  3. 设备时间是否准确")
                        Log.w(TAG, "  4. 查看 logcat 是否有支付宝相关的错误日志")
                    } else if (duration >= 1000) {
                        Log.d(TAG, "✓ 支付界面应该已经弹出（耗时 ${duration}ms）")
                    }
                    
                    // 如果返回4000，说明订单验证失败，但后端测试通过，可能是：
                    // 1. 沙箱支付宝 App 未安装或未登录
                    // 2. 设备时间不准确
                    // 3. 订单字符串在传输过程中被修改
                    // 4. 沙箱账号问题
                    if (result["resultStatus"] == "4000") {
                        Log.w(TAG, "⚠️ 返回 4000 错误（订单支付失败）")
                        Log.w(TAG, "但后端测试通过，说明后端配置是正确的")
                        Log.w(TAG, "可能的原因：")
                        Log.w(TAG, "  1. 沙箱支付宝 App 未正确安装或未登录")
                        Log.w(TAG, "  2. 设备时间不准确（订单包含时间戳）- 请检查设备时间设置")
                        Log.w(TAG, "  3. 订单字符串在传输过程中被修改")
                        Log.w(TAG, "  4. 同时安装了正式版和沙箱版支付宝，默认唤起了正式版")
                        Log.w(TAG, "  5. 沙箱测试账号未登录或账号不正确")
                        Log.w(TAG, "  6. 订单金额过大（沙箱环境可能有金额限制）")
                        
                        // 打印订单关键信息用于调试
                        try {
                            val bizContent = params["biz_content"] as? String ?: ""
                            val amountMatch = Regex("\"total_amount\"\\s*:\\s*\"([^\"]+)\"").find(bizContent)
                            val amount = amountMatch?.groupValues?.get(1)
                            Log.w(TAG, "当前订单金额: $amount 元")
                            if (amount != null) {
                                val amountValue = amount.toDoubleOrNull()
                                if (amountValue != null) {
                                    if (amountValue > 100) {
                                        Log.w(TAG, "⚠️ 订单金额较大（${amountValue}元），沙箱环境可能不支持大额支付")
                                        Log.w(TAG, "建议：先用0.01元测试，确认流程正常后再使用实际金额")
                                    } else if (amountValue > 10) {
                                        Log.w(TAG, "⚠️ 订单金额为${amountValue}元，建议先用0.01元测试")
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "解析订单金额时出错: ${e.message}")
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ payV2 调用异常", e)
                    e.printStackTrace()
                    // 返回错误结果
                    result = mapOf(
                        "resultStatus" to "6002",
                        "result" to "",
                        "memo" to "调起支付失败: ${e.message}"
                    )
                }
                
                // 确保有结果
                if (result == null) {
                    Log.e(TAG, "所有方法都失败，返回默认错误")
                    result = mapOf(
                        "resultStatus" to "6002",
                        "result" to "",
                        "memo" to "无法调起支付界面"
                    )
                }
                
                Log.d(TAG, "========== 支付返回 ==========")
                Log.d(TAG, "支付返回结果: resultStatus=${result["resultStatus"]}, memo=${result["memo"]}")
                Log.d(TAG, "支付返回完整结果: $result")
                
                // 如果是4000错误，打印更多调试信息
                if (result["resultStatus"] == "4000") {
                    Log.w(TAG, "⚠️ 支付返回4000错误（订单支付失败）")
                    Log.w(TAG, "可能原因：")
                    Log.w(TAG, "1. 订单签名验证失败 - 检查后端私钥/公钥配置")
                    Log.w(TAG, "2. 订单参数错误 - 检查订单金额、标题等参数")
                    Log.w(TAG, "3. 时间戳问题 - 检查设备时间是否准确")
                    Log.w(TAG, "4. 沙箱环境配置问题 - 检查notify_url和return_url")
                    Log.w(TAG, "5. 沙箱账号问题 - 确保使用正确的沙箱测试账号")
                    Log.w(TAG, "详细错误信息: ${result["result"]}")
                    Log.w(TAG, "memo: ${result["memo"]}")
                    
                    // 检查result字段是否有更多信息
                    val resultStr = result["result"] ?: ""
                    if (resultStr.isNotBlank()) {
                        Log.w(TAG, "result字段内容: $resultStr")
                    }
                } else if (result["resultStatus"] == "6001") {
                    Log.d(TAG, "用户取消了支付")
                } else if (result["resultStatus"] == "9000") {
                    Log.d(TAG, "✓ 支付成功")
                }
                
                val payResult = parsePayResult(result)
                Log.d(TAG, "支付结果解析完成: isSuccess=${payResult.isSuccess}, status=${payResult.resultStatus}")
                onResult(payResult)
            } catch (e: Exception) {
                Log.e(TAG, "========== 支付调用异常 ==========", e)
                e.printStackTrace()
                onResult(PayResult(
                    resultStatus = "6002",
                    result = "",
                    memo = "支付异常: ${e.message}",
                    isSuccess = false
                ))
            }
        }
    }
    
    /**
     * 解析支付结果
     */
    private fun parsePayResult(result: Map<String, String>): PayResult {
        val resultStatus = result["resultStatus"] ?: ""
        val resultStr = result["result"] ?: ""
        val memo = result["memo"] ?: ""
        
        // 9000: 支付成功
        // 8000: 正在处理中
        // 4000: 订单支付失败
        // 5000: 重复请求
        // 6001: 用户中途取消
        // 6002: 网络连接出错
        // 6004: 支付结果未知（有可能已经支付成功）
        val isSuccess = resultStatus == "9000" || resultStatus == "8000"
        
        return PayResult(
            resultStatus = resultStatus,
            result = resultStr,
            memo = memo,
            isSuccess = isSuccess
        )
    }
    
    /**
     * 支付结果数据类
     */
    data class PayResult(
        val resultStatus: String,
        val result: String,
        val memo: String,
        val isSuccess: Boolean
    ) {
        fun getStatusMessage(): String {
            return when (resultStatus) {
                "9000" -> "支付成功"
                "8000" -> "正在处理中，支付结果未知"
                "4000" -> {
                    val baseMsg = if (memo.isNotBlank()) memo else "订单支付失败"
                    "$baseMsg\n\n可能原因：\n1. 订单签名验证失败\n2. 订单参数错误\n3. 时间戳问题\n4. 沙箱环境配置问题\n\n建议：\n1. 检查后端日志确认订单创建是否成功\n2. 确认使用正确的沙箱测试账号\n3. 检查设备时间是否准确"
                }
                "5000" -> "重复请求"
                "6001" -> "用户中途取消"
                "6002" -> "网络连接出错"
                "6004" -> "支付结果未知（有可能已经支付成功）"
                else -> "未知错误: $memo"
            }
        }
    }
}

