package com.chargelink.worker

import android.app.Application
import com.amap.api.location.AMapLocationClient
import dagger.hilt.android.HiltAndroidApp

/**
 * 运维端 Application
 * - 初始化 Hilt
 * - 按照高德要求配置隐私合规
 */
@HiltAndroidApp
class ChargeLinkWorkerApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initAMapPrivacyConfig()
    }

    private fun initAMapPrivacyConfig() {
        // 使用任何高德 SDK 前需要先配置隐私合规
        AMapLocationClient.updatePrivacyShow(this, true, true)
        AMapLocationClient.updatePrivacyAgree(this, true)
    }
}













