package com.example.chargelinkapp

import android.app.Application
import android.content.Context
import android.util.Log
import com.amap.api.location.AMapLocationClient
import com.amap.api.maps2d.MapsInitializer
import dagger.hilt.android.HiltAndroidApp

/**
 * Application类
 * 用于初始化Hilt依赖注入
 */
@HiltAndroidApp
class ChargeLinkApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // 必须在初始化任何高德SDK组件之前设置隐私合规
        initAMapPrivacyConfig()
        initAMapMaps()
    }

    private fun initAMapPrivacyConfig() {
        try {
            // 按照高德要求，使用任何 SDK 前需要先配置隐私合规
            // 1. 使用 AMapLocationClient 的方法设置隐私合规（适用于 Location SDK）
            AMapLocationClient.updatePrivacyShow(this, true, true)
            AMapLocationClient.updatePrivacyAgree(this, true)
            Log.i("ChargeLinkApp", "AMapLocationClient privacy compliance configured")
            
            // 2. 尝试使用 PrivacyUtils 类（适用于 search SDK 9.7.0+）
            var searchSdkConfigured = false
            val possibleClasses = listOf(
                "com.amap.api.services.core.PrivacyUtils",
                "com.amap.api.services.core.Services",
                "com.amap.api.services.geocoder.GeocodeSearch"
            )
            
            for (className in possibleClasses) {
                try {
                    val clazz = Class.forName(className)
                    
                    // 尝试不同的方法签名
                    val methodSignatures = listOf(
                        // 签名1: updatePrivacyShow(Context, boolean, boolean)
                        Triple("updatePrivacyShow", arrayOf(Context::class.java, Boolean::class.java, Boolean::class.java), arrayOf(this, true, true)),
                        // 签名2: updatePrivacyShow(Context, boolean, int)
                        Triple("updatePrivacyShow", arrayOf(Context::class.java, Boolean::class.java, Int::class.java), arrayOf(this, true, 1)),
                        // 签名3: updatePrivacyShow(Context, int, int)
                        Triple("updatePrivacyShow", arrayOf(Context::class.java, Int::class.java, Int::class.java), arrayOf(this, 1, 1))
                    )
                    
                    var showMethodFound = false
                    for ((methodName, paramTypes, args) in methodSignatures) {
                        try {
                            val updatePrivacyShowMethod = clazz.getMethod(methodName, *paramTypes)
                            updatePrivacyShowMethod.invoke(null, *args)
                            showMethodFound = true
                            Log.d("ChargeLinkApp", "Found $methodName with signature: ${paramTypes.contentToString()}")
                            break
                        } catch (e: NoSuchMethodException) {
                            // 继续尝试下一个签名
                        }
                    }
                    
                    if (showMethodFound) {
                        // 尝试 updatePrivacyAgree 方法
                        val agreeMethodSignatures = listOf(
                            arrayOf(Context::class.java, Boolean::class.java),
                            arrayOf(Context::class.java, Int::class.java)
                        )
                        
                        var agreeMethodFound = false
                        for (paramTypes in agreeMethodSignatures) {
                            try {
                                val updatePrivacyAgreeMethod = clazz.getMethod("updatePrivacyAgree", *paramTypes)
                                val args = if (paramTypes[1] == Boolean::class.java) {
                                    arrayOf(this, true)
                                } else {
                                    arrayOf(this, 1)
                                }
                                updatePrivacyAgreeMethod.invoke(null, *args)
                                agreeMethodFound = true
                                Log.d("ChargeLinkApp", "Found updatePrivacyAgree with signature: ${paramTypes.contentToString()}")
                                break
                            } catch (e: NoSuchMethodException) {
                                // 继续尝试下一个签名
                            }
                        }
                        
                        if (agreeMethodFound) {
                            Log.i("ChargeLinkApp", "Search SDK privacy compliance configured using $className")
                            searchSdkConfigured = true
                            break // 成功设置，退出循环
                        }
                    }
                } catch (e: ClassNotFoundException) {
                    // 继续尝试下一个类
                } catch (e: Exception) {
                    Log.d("ChargeLinkApp", "Failed to use $className: ${e.message}")
                }
            }
            
            if (!searchSdkConfigured) {
                Log.w("ChargeLinkApp", "Could not configure search SDK privacy compliance using reflection")
            }
            
            Log.i("ChargeLinkApp", "Privacy compliance configuration completed")
        } catch (e: Exception) {
            Log.e("ChargeLinkApp", "Failed to configure privacy compliance: ${e.message}", e)
            // 不抛出异常，避免阻止应用启动，但会在日志中记录错误
        }
    }

    private fun initAMapMaps() {
        try {
            Log.i("ChargeLinkApp", "Initializing AMap Maps SDK...")
            // 初始化高德地图SDK
            MapsInitializer.initialize(this)
            Log.i("ChargeLinkApp", "AMap Maps SDK initialized successfully")
            
            // 检查API Key是否配置
            val apiKey = getString(R.string.amap_key)
            if (apiKey.isNullOrEmpty() || apiKey == "YOUR_AMAP_API_KEY_HERE") {
                Log.e("ChargeLinkApp", "WARNING: AMap API Key is not configured properly! Map may not display correctly.")
                Log.e("ChargeLinkApp", "Please replace 'YOUR_AMAP_API_KEY_HERE' with your actual AMap API Key in strings.xml")
            } else {
                Log.i("ChargeLinkApp", "AMap API Key is configured: ${apiKey.take(10)}...")
            }
        } catch (e: Exception) {
            Log.e("ChargeLinkApp", "Failed to initialize AMap Maps SDK: ${e.message}", e)
        }
    }
}
