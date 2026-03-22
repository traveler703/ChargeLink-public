package com.chargelink.worker.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.chargelink.worker.R
import com.chargelink.worker.data.api.OperationStaffApiService
import kotlinx.coroutines.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * 后台定位上传服务
 * 定时获取运维人员位置并上传到服务器
 */
class LocationUploadService : Service() {

    companion object {
        private const val TAG = "LocationUploadService"
        private const val CHANNEL_ID = "location_upload_channel"
        private const val NOTIFICATION_ID = 1001
        
        // 位置上传间隔（毫秒）- 1分钟
        private const val UPLOAD_INTERVAL_MS = 60 * 1000L
        
        // 定位间隔（毫秒）- 30秒
        private const val LOCATION_INTERVAL_MS = 30 * 1000L

        const val EXTRA_STAFF_ID = "staff_id"
        const val EXTRA_BASE_URL = "base_url"

        fun start(context: Context, staffId: Long, baseUrl: String) {
            val intent = Intent(context, LocationUploadService::class.java).apply {
                putExtra(EXTRA_STAFF_ID, staffId)
                putExtra(EXTRA_BASE_URL, baseUrl)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, LocationUploadService::class.java))
        }
    }

    private var locationClient: AMapLocationClient? = null
    private var apiService: OperationStaffApiService? = null
    private var staffId: Long = -1
    private var currentLatitude: Double = 0.0
    private var currentLongitude: Double = 0.0

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var uploadJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        staffId = intent?.getLongExtra(EXTRA_STAFF_ID, -1) ?: -1
        val baseUrl = intent?.getStringExtra(EXTRA_BASE_URL) ?: ""

        if (staffId == -1L || baseUrl.isEmpty()) {
            Log.e(TAG, "Invalid staffId or baseUrl, stopping service")
            stopSelf()
            return START_NOT_STICKY
        }

        // 初始化 API 服务
        initApiService(baseUrl)

        // 在前台运行
        startForeground(NOTIFICATION_ID, createNotification())

        // 初始化定位
        initLocationClient()

        // 开始定时上传
        startPeriodicUpload()

        Log.i(TAG, "LocationUploadService started for staffId: $staffId")
        return START_STICKY
    }

    private fun initApiService(baseUrl: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(OperationStaffApiService::class.java)
    }

    private fun initLocationClient() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Location permission not granted")
            return
        }

        try {
            locationClient = AMapLocationClient(applicationContext).apply {
                val option = AMapLocationClientOption().apply {
                    locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
                    interval = LOCATION_INTERVAL_MS
                    isNeedAddress = false
                    isOnceLocation = false
                }
                setLocationOption(option)
                setLocationListener { location ->
                    if (location != null && location.errorCode == 0) {
                        currentLatitude = location.latitude
                        currentLongitude = location.longitude
                        Log.d(TAG, "Location updated: $currentLatitude, $currentLongitude")
                    } else {
                        Log.w(TAG, "Location error: ${location?.errorCode} - ${location?.errorInfo}")
                    }
                }
                startLocation()
            }
            Log.i(TAG, "Location client initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to init location client", e)
        }
    }

    private fun startPeriodicUpload() {
        uploadJob?.cancel()
        uploadJob = serviceScope.launch {
            while (isActive) {
                delay(UPLOAD_INTERVAL_MS)
                uploadLocation()
            }
        }
    }

    private suspend fun uploadLocation() {
        if (currentLatitude == 0.0 && currentLongitude == 0.0) {
            Log.d(TAG, "No valid location yet, skip upload")
            return
        }

        try {
            val response = apiService?.updateLocation(staffId, currentLatitude, currentLongitude)
            if (response?.isSuccessful == true && response.body()?.code == 200) {
                Log.i(TAG, "Location uploaded successfully: $currentLatitude, $currentLongitude")
            } else {
                Log.w(TAG, "Location upload failed: ${response?.body()?.message}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Location upload error", e)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "位置上传服务",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "运维人员位置实时上传"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle("ChargeLink 运维")
        .setContentText("位置服务运行中")
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setOngoing(true)
        .build()

    override fun onDestroy() {
        super.onDestroy()
        uploadJob?.cancel()
        serviceScope.cancel()
        locationClient?.stopLocation()
        locationClient?.onDestroy()
        locationClient = null
        Log.i(TAG, "LocationUploadService destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
