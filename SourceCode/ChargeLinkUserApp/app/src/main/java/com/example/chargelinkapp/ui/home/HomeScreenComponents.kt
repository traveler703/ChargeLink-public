package com.example.chargelinkapp.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.util.Log
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import com.example.chargelinkapp.utils.NavigationHelper
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import android.os.Bundle
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.amap.api.location.AMapLocationListener
import com.amap.api.maps2d.AMap
import com.amap.api.maps2d.AMapOptions
import com.amap.api.maps2d.CameraUpdateFactory
import com.amap.api.maps2d.LocationSource
import com.amap.api.maps2d.UiSettings
import com.amap.api.maps2d.model.BitmapDescriptorFactory
import com.amap.api.maps2d.model.LatLng
import com.amap.api.maps2d.model.MarkerOptions
import com.amap.api.maps2d.model.MyLocationStyle
import com.example.chargelinkapp.data.model.Station
import com.example.chargelinkapp.data.model.StationStatus
import com.example.chargelinkapp.data.model.StationType
import com.amap.api.maps2d.MapView as AMapView
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/**
 * 创建圆形目标靶形状的图标
 * 包含同心圆设计，外圈、中圈和中心点
 */
private fun createTargetIcon(context: Context): com.amap.api.maps2d.model.BitmapDescriptor {
    val size = 80 // 图标大小
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    
    val centerX = size / 2f
    val centerY = size / 2f
    // 中圈 - 蓝色圆圈
    val middlePaint = Paint().apply {
        color = AndroidColor.parseColor("#2196F3") // 蓝色
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    canvas.drawCircle(centerX, centerY, size * 0.25f, middlePaint)
    // 中圈边框 - 白色
    val middleStrokePaint = Paint().apply {
        color = AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
        isAntiAlias = true
    }
    canvas.drawCircle(centerX, centerY, size * 0.25f, middleStrokePaint)
    // 中心点 - 红色
    val centerPaint = Paint().apply {
        color = AndroidColor.parseColor("#F44336") // 红色
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    canvas.drawCircle(centerX, centerY, size * 0.1f, centerPaint)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun MapView(
    stations: List<Station>,
    selectedStation: Station?,
    serviceType: StationType,
    favorites: Set<Int>,
    hasLocationPermission: Boolean,
    onStationClick: (Station) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onUserLocationChange: (Double, Double) -> Unit,
    onRequestLocationPermission: () -> Unit = {}
) {
    Log.d("MapView", "MapView重组 - stations数量=${stations.size}, serviceType=$serviceType, selectedStation=${selectedStation?.name}")
    val context = LocalContext.current
    val mapView = rememberAMapViewWithLifecycle()
    val locationSource = rememberLocationSource()
    val userLocation by locationSource.currentLocation
    var aMap by remember { mutableStateOf<AMap?>(null) }
    var userMarker by remember { mutableStateOf<com.amap.api.maps2d.model.Marker?>(null) }
    var cameraInitialized by remember { mutableStateOf(false) }
    var userCentered by remember { mutableStateOf(false) }
    var lastReportedLocation by remember { mutableStateOf<LatLng?>(null) }

    LaunchedEffect(aMap, stations.size, selectedStation?.id, favorites.size) {
        Log.d("MapView", "LaunchedEffect触发 - aMap=${aMap != null}, stations数量=${stations.size}, selectedStation=${selectedStation?.name}, favorites数量=${favorites.size}")
        aMap?.renderStations(stations, selectedStation, favorites)
        if (!cameraInitialized) {
            val initialStation = selectedStation ?: stations.firstOrNull()
            initialStation?.let {
                aMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(it.toLatLng(), 13f))
                cameraInitialized = true
            }
        }
    }

    // 专门监听服务类型变化，确保地图及时刷新
    LaunchedEffect(serviceType) {
        Log.d("MapView", "服务类型变化触发 - serviceType=$serviceType, stations数量=${stations.size}")
        aMap?.renderStations(stations, selectedStation, favorites)
    }

    LaunchedEffect(aMap, selectedStation) {
        selectedStation?.let { station ->
            aMap?.animateCamera(
                CameraUpdateFactory.newLatLngZoom(station.toLatLng(), 15f)
            )
            userCentered = true
        }
    }

    LaunchedEffect(aMap, userLocation, hasLocationPermission) {
        if (hasLocationPermission) {
            if (!userCentered && selectedStation == null) {
                userLocation?.let { location ->
                    aMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
                    cameraInitialized = true
                    userCentered = true
                }
            }
            userLocation?.let { location ->
                val shouldReport = lastReportedLocation?.let { previous ->
                    val moved = hasMovedEnough(previous, location)
                    if (moved) {
                        Log.d("MapView", "位置变化足够大 (${calculateDistanceMeters(previous.latitude, previous.longitude, location.latitude, location.longitude).toInt()}m > ${LOCATION_UPDATE_THRESHOLD_METERS}m)，触发站点更新")
                    } else {
                        Log.d("MapView", "位置变化不足 (${calculateDistanceMeters(previous.latitude, previous.longitude, location.latitude, location.longitude).toInt()}m < ${LOCATION_UPDATE_THRESHOLD_METERS}m)，跳过站点更新")
                    }
                    moved
                } ?: run {
                    // 第一次定位时总是报告，但只报告一次
                    Log.d("MapView", "首次定位成功，触发站点更新: lat=${location.latitude}, lng=${location.longitude}")
                    true
                }
                if (shouldReport) {
                    lastReportedLocation = location
                    onUserLocationChange(location.latitude, location.longitude)
                }
                // 只有在有权限时才显示蓝点标记
                aMap?.let { map ->
                    if (userMarker == null) {
                        // 创建圆形目标靶形状的图标
                        val targetIcon = createTargetIcon(context)
                        userMarker = map.addMarker(
                            MarkerOptions()
                                .position(location)
                                .icon(targetIcon)
                                .anchor(0.5f, 0.5f)
                                .zIndex(1000f)
                                .title("当前位置")
                        )
                        // 注意：用户位置标记不需要设置object，因为它不会被renderStations影响
                    } else {
                        userMarker?.position = location
                    }
                }
            }
        } else {
            // 没有权限时移除用户位置标记
            userMarker?.remove()
            userMarker = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE0F2FE),
                        Color(0xFFF0FDF4)
                    )
                )
            )
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { mapView },
            update = { view ->
                Log.i("MapView", "AndroidView update called, aMap is null: ${aMap == null}")
                if (aMap == null) {
                    Log.i("MapView", "Starting AMap initialization...")
                    try {
                        aMap = view.map
                        Log.i("MapView", "AMap instance created successfully: ${aMap != null}")
                        
                        if (aMap != null) {
                            Log.i("MapView", "Configuring AMap...")
                            aMap?.setLocationSource(locationSource)
                            aMap?.configureMap(context, locationSource, hasLocationPermission)
                            aMap?.setOnMarkerClickListener { marker ->
                                (marker.`object` as? Int)?.let { stationId ->
                                    stations.firstOrNull { it.id == stationId }?.let { station ->
                                        onStationClick(station)
                                        // 点击站点时立即移动相机到该站点
                                        aMap?.animateCamera(
                                            CameraUpdateFactory.newLatLngZoom(station.toLatLng(), 15f)
                                        )
                                        marker.showInfoWindow()
                                    }
                                }
                                true
                            }
                            Log.i("MapView", "AMap configuration completed successfully")
                        } else {
                            Log.e("MapView", "Failed to create AMap instance - map is null")
                        }
                    } catch (e: Exception) {
                        Log.e("MapView", "Error initializing AMap: ${e.message}", e)
                    }
                } else {
                    Log.i("MapView", "AMap already initialized, skipping")
                }
            }
        )

        MapControls(
            onLocateMe = {
                if (hasLocationPermission) {
                    val targetLatLng = userLocation ?: selectedStation?.toLatLng() ?: stations.firstOrNull()?.toLatLng()
                    targetLatLng?.let {
                        aMap?.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(it, 15f)
                        )
                        userCentered = true
                    }
                } else {
                    // 没有权限时请求权限
                    onRequestLocationPermission()
                }
            },
            onZoomIn = { aMap?.animateCamera(CameraUpdateFactory.zoomIn()) },
            onZoomOut = { aMap?.animateCamera(CameraUpdateFactory.zoomOut()) },
            modifier = Modifier.align(Alignment.TopEnd)
        )

        MapLegend(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 80.dp)
        )
    }
}

@Composable
fun MapControls(
    onLocateMe: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Locate button
        FloatingActionButton(
            onClick = onLocateMe,
            modifier = Modifier.size(40.dp),
            containerColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "定位",
                tint = Color(0xFF1E90FF),
                modifier = Modifier.size(20.dp)
            )
        }
        
        // Zoom in
        FloatingActionButton(
            onClick = onZoomIn,
            modifier = Modifier.size(40.dp),
            containerColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = "+",
                fontSize = 18.sp,
                color = Color(0xFF111827)
            )
        }
        
        // Zoom out
        FloatingActionButton(
            onClick = onZoomOut,
            modifier = Modifier.size(40.dp),
            containerColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = "-",
                fontSize = 18.sp,
                color = Color(0xFF111827)
            )
        }
    }
}

@Composable
fun MapLegend(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "图例",
                fontSize = 12.sp,
                color = Color(0xFF6B7280),
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            LegendItem("充电桩-空闲", Color(0xFF32CD32))
            LegendItem("换电柜-可用", Color(0xFF32CD32))
            LegendItem("占用中", Color(0xFFFFA500))
            LegendItem("故障", Color(0xFFEF4444))
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, androidx.compose.foundation.shape.CircleShape)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFF111827)
        )
    }
}

@Composable
fun rememberLocationSource(): ComposeLocationSource {
    val context = LocalContext.current
    val source = remember {
        ComposeLocationSource(context.applicationContext)
    }
    DisposableEffect(source) {
        onDispose {
            source.dispose()
        }
    }
    return source
}

class ComposeLocationSource(context: Context) : LocationSource, AMapLocationListener {
    private val appContext = context.applicationContext
    private val client: AMapLocationClient = AMapLocationClient(appContext).apply {
        // 初始化定位参数（主线程调用）
        val option = AMapLocationClientOption().apply {
            // 高精度模式
            locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
            // 连续定位，5秒一次（减少频繁更新）
            interval = 5000
            // 需要地址信息
            isNeedAddress = true
            // 不使用仅一次最新定位
            isOnceLocationLatest = false
            // 推荐设置场景：签到
            setLocationPurpose(AMapLocationClientOption.AMapLocationPurpose.SignIn)
            // 关闭缓存，保证实时
            isLocationCacheEnable = false
            // 合理的超时时间（30秒）
            httpTimeOut = 30_000
            Log.d("ComposeLocationSource", "定位参数已配置: mode=高精度, interval=5000ms, httpTimeout=30s")
        }
        setLocationOption(option)
        setLocationListener(this@ComposeLocationSource)
        // 注意：不要在初始化时自动启动定位，应该在权限授予后再启动
        // stopLocation()  // 不在这里启动定位
        // startLocation() // 不在这里启动定位
    }

    private var locationChangedListener: LocationSource.OnLocationChangedListener? = null
    private var started = false

    // 默认位置：用户位置获取失败时使用
    private val _currentLocation = mutableStateOf(LatLng(DEFAULT_LATITUDE, DEFAULT_LONGITUDE))
    val currentLocation: State<LatLng?> = _currentLocation

    fun start() {
        if (!started) {
            Log.i("ComposeLocationSource", "启动定位服务...")
            client.startLocation()
            started = true
            Log.i("ComposeLocationSource", "定位服务已启动")
        } else {
            Log.d("ComposeLocationSource", "定位服务已在运行中")
        }
    }

    fun stop() {
        if (started) {
            client.stopLocation()
            started = false
        }
    }

    fun dispose() {
        stop()
        client.onDestroy()
    }

    override fun activate(listener: LocationSource.OnLocationChangedListener) {
        Log.d("ComposeLocationSource", "LocationSource被激活")
        locationChangedListener = listener
        start()
    }

    override fun deactivate() {
        locationChangedListener = null
        stop()
    }

    override fun onLocationChanged(location: AMapLocation?) {
        Log.d("ComposeLocationSource", "收到定位回调: location=${location != null}, errorCode=${location?.errorCode ?: -1}")
        
        if (location != null && location.errorCode == 0) {
            // 确保回调给地图的蓝点更新
            locationChangedListener?.onLocationChanged(location)
            // 更新本地位置状态
            val newLocation = LatLng(location.latitude, location.longitude)
            _currentLocation.value = newLocation
            
            // 添加详细日志
            Log.i("ComposeLocationSource", "✅ 定位成功: lat=${location.latitude}, lng=${location.longitude}, accuracy=${location.accuracy}m, address=${location.address}")
        } else {
            // 定位失败时记录详细错误信息
            val errorCode = location?.errorCode ?: -1
            val errorInfo = location?.errorInfo ?: "位置对象为null"
            Log.e("ComposeLocationSource", "❌ 定位失败: errorCode=$errorCode, errorInfo=$errorInfo")
            
            // 常见错误码说明
            when (errorCode) {
                4 -> Log.e("ComposeLocationSource", "定位失败原因: 网络连接异常，请检查网络设置")
                5 -> Log.e("ComposeLocationSource", "定位失败原因: 定位失败，请检查GPS设置")
                6 -> Log.e("ComposeLocationSource", "定位失败原因: 定位服务返回超时")
                7 -> Log.e("ComposeLocationSource", "定位失败原因: 定位初始化失败，请检查权限")
                12 -> Log.e("ComposeLocationSource", "定位失败原因: 缺少定位权限")
                else -> Log.e("ComposeLocationSource", "定位失败原因: 未知错误 (errorCode=$errorCode)")
            }
        }
    }
}

@Composable
fun rememberAMapViewWithLifecycle(): AMapView {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        Log.i("MapView", "Creating AMapView instance...")
        AMapView(context).apply {
            Log.i("MapView", "AMapView created successfully")
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = object : DefaultLifecycleObserver {
            override fun onCreate(owner: LifecycleOwner) {
                Log.i("MapView", "AMapView onCreate called")
                try {
                    mapView.onCreate(Bundle())
                    Log.i("MapView", "AMapView onCreate completed")
                } catch (e: Exception) {
                    Log.e("MapView", "Error in AMapView onCreate: ${e.message}", e)
                }
            }

            override fun onResume(owner: LifecycleOwner) {
                Log.i("MapView", "AMapView onResume called")
                try {
                    mapView.onResume()
                    Log.i("MapView", "AMapView onResume completed")
                } catch (e: Exception) {
                    Log.e("MapView", "Error in AMapView onResume: ${e.message}", e)
                }
            }

            override fun onPause(owner: LifecycleOwner) {
                Log.i("MapView", "AMapView onPause called")
                try {
                    mapView.onPause()
                } catch (e: Exception) {
                    Log.e("MapView", "Error in AMapView onPause: ${e.message}", e)
                }
            }

            override fun onDestroy(owner: LifecycleOwner) {
                Log.i("MapView", "AMapView onDestroy called")
                try {
                    mapView.onDestroy()
                } catch (e: Exception) {
                    Log.e("MapView", "Error in AMapView onDestroy: ${e.message}", e)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            Log.i("MapView", "Removing AMapView lifecycle observer")
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                mapView.onDestroy()
            } catch (e: Exception) {
                Log.e("MapView", "Error in AMapView final onDestroy: ${e.message}", e)
            }
        }
    }

    return mapView
}

private fun AMap.configureMap(
        context: Context,
        locationSource: ComposeLocationSource,
        hasLocationPermission: Boolean
    ) {
        Log.d("MapView", "Configuring AMap...")
        
        // 检查地图状态
        try {
            Log.i("MapView", "Current map type: $mapType")
            Log.i("MapView", "Map center: $cameraPosition")
            Log.i("MapView", "Map max zoom: $maxZoomLevel, min zoom: $minZoomLevel")
        } catch (e: Exception) {
            Log.e("MapView", "Error checking map status: ${e.message}")
        }
        
        // 设置地图类型为标准地图
        mapType = AMap.MAP_TYPE_NORMAL
        Log.d("MapView", "Map type set to NORMAL")
        
        uiSettings.apply {
            isZoomControlsEnabled = false
            isMyLocationButtonEnabled = false
            logoPosition = AMapOptions.LOGO_POSITION_BOTTOM_LEFT
        }
        Log.d("MapView", "UI settings configured")
        if (hasLocationPermission) {
            enableLocationLayerIfGranted(context, locationSource)
        }
        Log.d("MapView", "AMap configuration completed")
    }

// 维护充电站标记列表，避免清除用户位置标记
private val stationMarkers = mutableListOf<com.amap.api.maps2d.model.Marker>()

private fun AMap.renderStations(
    stations: List<Station>,
    selectedStation: Station?,
    favorites: Set<Int>
) {
    Log.d("MapView", "renderStations: 开始渲染站点，数量=${stations.size}, 选中站点=${selectedStation?.name}")
    
    // 清除现有的充电站标记
    Log.d("MapView", "renderStations: 清除现有标记，数量=${stationMarkers.size}")
    stationMarkers.forEach { it.remove() }
    stationMarkers.clear()
    
    // 添加新的充电站标记
    stations.forEach { station ->
        Log.d("MapView", "renderStations: 添加站点标记 - ${station.name} (类型=${station.type}, 状态=${station.status})")
        val markerOptions = MarkerOptions()
            .position(station.toLatLng())
            .title(station.name)
            .snippet(buildSnippet(station, favorites.contains(station.id)))
            .icon(BitmapDescriptorFactory.defaultMarker(station.markerHue()))
        val marker = addMarker(markerOptions)
        marker?.`object` = station.id
        if (selectedStation?.id == station.id) {
            marker?.showInfoWindow()
        }
        // 将标记添加到列表中
        if (marker != null) {
            stationMarkers.add(marker)
        }
    }
    Log.d("MapView", "renderStations: 完成渲染，新标记数量=${stationMarkers.size}")
}

private fun buildSnippet(station: Station, isFavorite: Boolean): String {
    val tag = if (isFavorite) "★ 收藏" else null
    val status = when (station.status) {
        StationStatus.AVAILABLE -> "空闲"
        StationStatus.OCCUPIED -> "占用中"
        StationStatus.FAULT -> "故障"
    }
    val details = listOfNotNull(
        station.address.takeIf { it.isNotBlank() },
        "状态: $status",
        station.availableCount.takeIf { it > 0 }?.let { "可用: $it" },
        tag
    )
    return details.joinToString(" | ")
}

private fun Station.markerHue(): Float = when (status) {
    StationStatus.FAULT -> BitmapDescriptorFactory.HUE_RED
    StationStatus.OCCUPIED -> BitmapDescriptorFactory.HUE_ORANGE
    // 所有可用（无论充电/换电/综合）都显示绿色
    StationStatus.AVAILABLE -> BitmapDescriptorFactory.HUE_GREEN
}

private fun Station.toLatLng() = LatLng(lat, lng)

@SuppressLint("MissingPermission")
private fun AMap.enableLocationLayerIfGranted(
    context: Context,
    locationSource: ComposeLocationSource
) {
    val fineGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    if (fineGranted || coarseGranted) {
        Log.i("MapView", "定位权限已授予，启用定位功能 (fine=$fineGranted, coarse=$coarseGranted)")
        val style = MyLocationStyle().apply {
            // 使用 LOCATION_TYPE_FOLLOW 模式，蓝点持续显示且跟随用户位置
            myLocationType(MyLocationStyle.LOCATION_TYPE_FOLLOW)
            // 设置蓝点样式
            strokeColor(AndroidColor.TRANSPARENT)
            radiusFillColor(AndroidColor.argb(60, 30, 144, 255))
            // 不设置自定义图标，使用默认蓝点样式
        }
        setMyLocationStyle(style)
        setMyLocationEnabled(true)
        locationSource.start()
    } else {
        Log.w("MapView", "定位权限未授予，无法启用定位功能 (fine=$fineGranted, coarse=$coarseGranted)")
        locationSource.stop()
        setMyLocationEnabled(false)
    }
}

private fun hasMovedEnough(old: LatLng, new: LatLng): Boolean {
    val distance = calculateDistanceMeters(
        old.latitude,
        old.longitude,
        new.latitude,
        new.longitude
    )
    return distance > LOCATION_UPDATE_THRESHOLD_METERS
}

private fun calculateDistanceMeters(
    lat1: Double,
    lng1: Double,
    lat2: Double,
    lng2: Double
): Double {
    val earthRadius = 6371000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val sinLat = sin(dLat / 2)
    val sinLng = sin(dLng / 2)
    val a = sinLat * sinLat +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sinLng * sinLng
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return earthRadius * c
}

// 增加距离阈值到80米，避免GPS精度波动导致的频繁更新
private const val LOCATION_UPDATE_THRESHOLD_METERS = 80.0
private const val DEFAULT_LATITUDE = 31.285646
private const val DEFAULT_LONGITUDE = 121.214734

@Composable
fun ListView(
    stations: List<Station>,
    favorites: Set<Int>,
    onStationClick: (Station) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onNavigate: (String, Station?) -> Unit
) {
    if (stations.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "暂无符合条件的站点",
                    color = Color(0xFF9CA3AF),
                    fontSize = 16.sp
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(stations) { station ->
                StationCard(
                    station = station,
                    isFavorite = favorites.contains(station.id),
                    onClick = { onStationClick(station) },
                    onToggleFavorite = { onToggleFavorite(station.id) }
                )
            }
        }
    }
}

@Composable
fun StationCard(
    station: Station,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = station.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "收藏",
                                tint = if (isFavorite) Color(0xFFEF4444) else Color(0xFFD1D5DB),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = station.address,
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatDistance(station.distance),
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Status badge
                Surface(
                    color = getStatusColor(station.status),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = getStatusText(station.status),
                        fontSize = 12.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationDetailSheet(
    station: Station,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onViewDetail: () -> Unit,
    onNavigate: () -> Unit
) {
    val context = LocalContext.current
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Handle bar
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color(0xFFD1D5DB), RoundedCornerShape(2.dp))
                    .align(Alignment.CenterHorizontally)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = station.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "收藏",
                                tint = if (isFavorite) Color(0xFFEF4444) else Color(0xFFD1D5DB),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = getStatusColor(station.status),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = getStatusText(station.status),
                            fontSize = 12.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "关闭",
                        tint = Color(0xFF9CA3AF)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Address and distance
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF6B7280),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = station.address,
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = null,
                    tint = Color(0xFF6B7280),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "距您 ${formatDistance(station.distance)}",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Station info
            Surface(
                color = Color(0xFFF9FAFB),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 充电桩信息
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = Color(0xFF32CD32),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "充电桩",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = station.chargingAvailable ?: when (station.type) {
                                com.example.chargelinkapp.data.model.StationType.CHARGING, 
                                com.example.chargelinkapp.data.model.StationType.INTEGRATED -> "${station.availableCount}/${station.totalCount}"
                                else -> "0/0"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                    }
                    
                    // 换电柜信息
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = null,
                                tint = Color(0xFF1E90FF),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "换电柜",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = station.swapAvailable ?: when (station.type) {
                                com.example.chargelinkapp.data.model.StationType.SWAP, 
                                com.example.chargelinkapp.data.model.StationType.INTEGRATED -> "${station.availableCount}/${station.totalCount}"
                                else -> "0/0"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Action buttons
            Button(
                onClick = onViewDetail,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Text(
                    text = "查看详情",
                    color = Color(0xFF111827)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        NavigationHelper.navigateToStation(context, station)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        tint = Color(0xFF1E90FF),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "导航",
                        color = Color(0xFF1E90FF)
                    )
                }
                
                Button(
                    onClick = onNavigate,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E90FF)
                    ),
                    enabled = station.status != StationStatus.FAULT
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "扫码",
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    filters: com.example.chargelinkapp.ui.viewmodel.FilterOptions,
    onFiltersChange: (String?, String?, String?) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var distance by remember { mutableStateOf(filters.distance) }
    var status by remember { mutableStateOf(filters.status) }
    var sortBy by remember { mutableStateOf(filters.sortBy) }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 24.dp)
                .padding(bottom = 32.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = "筛选条件",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Distance filter
            Text(
                text = "距离范围",
                fontSize = 14.sp,
                color = Color(0xFF374151),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("1km", "3km", "5km").forEach { option ->
                    Button(
                        onClick = { distance = option },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (distance == option) {
                                Color(0xFF1E90FF)
                            } else {
                                Color.White
                            }
                        ),
                        border = if (distance != option) {
                            BorderStroke(1.dp, Color(0xFFE5E7EB))
                        } else null,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "${option}内",
                            fontSize = 14.sp,
                            color = if (distance == option) Color.White else Color(0xFF111827)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Status filter
            Text(
                text = "站点状态",
                fontSize = 14.sp,
                color = Color(0xFF374151),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("all" to "全部", "available" to "仅空闲").forEach { (value, label) ->
                    Button(
                        onClick = { status = value },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (status == value) {
                                Color(0xFF1E90FF)
                            } else {
                                Color.White
                            }
                        ),
                        border = if (status != value) {
                            BorderStroke(1.dp, Color(0xFFE5E7EB))
                        } else null,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            color = if (status == value) Color.White else Color(0xFF111827)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Sort filter
            Text(
                text = "排序方式",
                fontSize = 14.sp,
                color = Color(0xFF374151),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("distance" to "距离优先", "price" to "价格优先").forEach { (value, label) ->
                    Button(
                        onClick = { sortBy = value },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sortBy == value) {
                                Color(0xFF1E90FF)
                            } else {
                                Color.White
                            }
                        ),
                        border = if (sortBy != value) {
                            BorderStroke(1.dp, Color(0xFFE5E7EB))
                        } else null,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            color = if (sortBy == value) Color.White else Color(0xFF111827)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        distance = "3km"
                        status = "all"
                        sortBy = "distance"
                        onReset()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "重置",
                        fontSize = 16.sp,
                        color = Color(0xFF111827)
                    )
                }
                
                Button(
                    onClick = {
                        onFiltersChange(distance, status, sortBy)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E90FF)
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "确定",
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// Helper functions
fun formatDistance(meters: Int): String {
    return if (meters < 1000) {
        "${meters}m"
    } else {
        "${(meters / 1000.0).format(1)}km"
    }
}

fun Double.format(decimals: Int): String {
    return "%.${decimals}f".format(this)
}

fun getStatusColor(status: StationStatus): Color {
    return when (status) {
        StationStatus.AVAILABLE -> Color(0xFF32CD32)
        StationStatus.OCCUPIED -> Color(0xFFFFA500)
        StationStatus.FAULT -> Color(0xFFEF4444)
    }
}

fun getStatusText(status: StationStatus): String {
    return when (status) {
        StationStatus.AVAILABLE -> "空闲"
        StationStatus.OCCUPIED -> "占用中"
        StationStatus.FAULT -> "故障"
    }
}



