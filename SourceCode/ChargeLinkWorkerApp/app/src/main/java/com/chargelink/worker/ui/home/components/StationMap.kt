package com.chargelink.worker.ui.home.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.amap.api.location.AMapLocationListener
import com.amap.api.maps2d.AMap
import com.amap.api.maps2d.AMapOptions
import com.amap.api.maps2d.CameraUpdateFactory
import com.amap.api.maps2d.LocationSource
import com.amap.api.maps2d.model.BitmapDescriptor
import com.amap.api.maps2d.model.BitmapDescriptorFactory
import com.amap.api.maps2d.model.LatLng
import com.amap.api.maps2d.model.MarkerOptions
import com.amap.api.maps2d.model.MyLocationStyle
import com.amap.api.maps2d.MapView as AMapView
import com.chargelink.worker.data.models.Station
import com.chargelink.worker.ui.theme.Red500

@Composable
fun StationMap(
    stations: List<Station>,
    onStationClick: (Station) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mapView = rememberAMapViewWithLifecycle()
    val locationSource = rememberLocationSource()
    val userLocation by locationSource.currentLocation
    var aMap by remember { mutableStateOf<AMap?>(null) }
    var currentZoom by remember { mutableStateOf(12f) }

    LaunchedEffect(aMap, stations) {
        aMap?.renderStations(stations)
        if (stations.isNotEmpty()) {
            aMap?.moveCamera(
                CameraUpdateFactory.newLatLngZoom(
                    stations.first().toLatLng(),
                    currentZoom
                )
            )
        }
    }

    LaunchedEffect(aMap, userLocation) {
        userLocation?.let { location ->
            aMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
            currentZoom = 15f
        }
    }

    Box(
        modifier = modifier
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
                if (aMap == null) {
                    aMap = view.map
                    aMap?.setLocationSource(locationSource)
                    aMap?.configureMap(context, locationSource)
                    aMap?.setOnMarkerClickListener { marker ->
                        (marker.`object` as? String)?.let { stationId ->
                            stations.firstOrNull { it.id == stationId }?.let { station ->
                                onStationClick(station)
                                aMap?.animateCamera(
                                    CameraUpdateFactory.newLatLngZoom(station.toLatLng(), 15f)
                                )
                                marker.showInfoWindow()
                            }
                        }
                        true
                    }
                }
            }
        )

        // 地图控制按钮（定位 + 放大/缩小）
        MapControls(
            onLocateMe = {
                val target = userLocation ?: stations.firstOrNull()?.toLatLng()
                target?.let {
                    currentZoom = 15f
                    aMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(it, currentZoom))
                }
            },
            onZoomIn = {
                currentZoom += 1f
                aMap?.animateCamera(CameraUpdateFactory.zoomIn())
            },
            onZoomOut = {
                currentZoom -= 1f
                aMap?.animateCamera(CameraUpdateFactory.zoomOut())
            },
            modifier = Modifier.align(Alignment.TopEnd)
        )

        // 简单图例
        Card(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = "站点状态图例",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = "🔴 红色：有待处理工单",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = "🟢 绿色：无待处理工单",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun MapControls(
    onLocateMe: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FloatingActionButton(
            onClick = onLocateMe,
            modifier = Modifier.size(40.dp),
            containerColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "定位",
                tint = Color(0xFF1E90FF)
            )
        }

        FloatingActionButton(
            onClick = onZoomIn,
            modifier = Modifier.size(40.dp),
            containerColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Text(text = "+", fontSize = 18.sp, color = Color(0xFF111827))
        }

        FloatingActionButton(
            onClick = onZoomOut,
            modifier = Modifier.size(40.dp),
            containerColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Text(text = "-", fontSize = 18.sp, color = Color(0xFF111827))
        }
    }
}

@Composable
private fun rememberAMapViewWithLifecycle(): AMapView {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        AMapView(context).apply {
            onCreate(null)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                mapView.onResume()
            }

            override fun onPause(owner: LifecycleOwner) {
                mapView.onPause()
            }

            override fun onDestroy(owner: LifecycleOwner) {
                mapView.onDestroy()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    return mapView
}

@Composable
private fun rememberLocationSource(): ComposeLocationSource {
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
        val option = AMapLocationClientOption().apply {
            locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
            interval = 2000
            isNeedAddress = false
            isOnceLocationLatest = false
            setLocationPurpose(AMapLocationClientOption.AMapLocationPurpose.SignIn)
            isLocationCacheEnable = false
            httpTimeOut = 20_000
        }
        setLocationOption(option)
        setLocationListener(this@ComposeLocationSource)
        stopLocation()
        startLocation()
    }

    private var locationChangedListener: LocationSource.OnLocationChangedListener? = null
    private var started = false

    private val _currentLocation = mutableStateOf<LatLng?>(null)
    val currentLocation: State<LatLng?> = _currentLocation

    fun start() {
        if (!started) {
            client.startLocation()
            started = true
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
        locationChangedListener = listener
        start()
    }

    override fun deactivate() {
        locationChangedListener = null
        stop()
    }

    override fun onLocationChanged(location: AMapLocation?) {
        if (location != null && location.errorCode == 0) {
            locationChangedListener?.onLocationChanged(location)
            _currentLocation.value = LatLng(location.latitude, location.longitude)
        }
    }
}

private fun AMap.configureMap(
    context: Context,
    locationSource: ComposeLocationSource
) {
    uiSettings.apply {
        isZoomControlsEnabled = false
        isMyLocationButtonEnabled = false
        logoPosition = AMapOptions.LOGO_POSITION_BOTTOM_LEFT
    }
    enableLocationLayerIfGranted(context, locationSource)
}

private fun AMap.renderStations(
    stations: List<Station>
) {
    clear()
    stations.forEach { station ->
        val latLng = station.toLatLng()

        // 跳过无效坐标的站点
        if (latLng.latitude == 0.0 && latLng.longitude == 0.0) {
            return@forEach
        }

        // 根据是否有工单选择颜色
        val markerColor = if (station.workOrderCount > 0) {
            BitmapDescriptorFactory.HUE_RED
        } else {
            BitmapDescriptorFactory.HUE_GREEN
        }

        // 尝试创建自定义标记，如果失败则使用默认标记
        val customIcon = createNumberMarker(this, station.workOrderCount.toString(), markerColor)
        val markerOptions = MarkerOptions()
            .position(latLng)
            .title(station.name)
            .snippet("${station.address}\n待维修工单：${station.workOrderCount} 个")
            .icon(customIcon ?: BitmapDescriptorFactory.defaultMarker(markerColor))
        val marker = addMarker(markerOptions)
        marker?.`object` = station.id
    }
}

/**
 * 创建带有数字的标记图标
 */
private fun createNumberMarker(
    aMap: AMap,
    number: String,
    color: Float
): BitmapDescriptor? {
    return try {
        // 创建位图
        val bitmap = android.graphics.Bitmap.createBitmap(80, 80, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)

        // 背景颜色
        val bgColor = when (color) {
            BitmapDescriptorFactory.HUE_RED -> android.graphics.Color.parseColor("#F44336") // 红色
            BitmapDescriptorFactory.HUE_GREEN -> android.graphics.Color.parseColor("#4CAF50") // 绿色
            else -> android.graphics.Color.GRAY
        }

        // 绘制圆形背景
        val bgPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            setColor(bgColor)
        }
        canvas.drawCircle(40f, 40f, 38f, bgPaint)

        // 绘制数字
        val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            setColor(android.graphics.Color.WHITE)
            textSize = 40f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(number, 40f, 55f, textPaint)

        BitmapDescriptorFactory.fromBitmap(bitmap)
    } catch (e: Exception) {
        e.printStackTrace()
        // 出错时返回null，使用默认标记
        null
    }
}

private fun Station.toLatLng(): LatLng {
    // 验证坐标的有效性
    val validLat = latitude in 10.0..60.0  // 中国境内纬度范围
    val validLng = longitude in 70.0..140.0 // 中国境内经度范围

    return if (validLat && validLng) {
        LatLng(latitude, longitude)
    } else {
        // 返回一个默认位置（比如北京市中心）
        LatLng(39.9042, 116.4074)
    }
}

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
        val style = MyLocationStyle().apply {
            strokeColor(0x00000000)
            radiusFillColor(0x3C1E90FF)
        }
        setMyLocationStyle(style)
        setMyLocationEnabled(true)
        locationSource.start()
    } else {
        locationSource.stop()
        setMyLocationEnabled(false)
    }
}
