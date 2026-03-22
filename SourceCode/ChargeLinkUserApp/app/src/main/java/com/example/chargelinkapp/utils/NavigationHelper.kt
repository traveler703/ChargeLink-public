package com.example.chargelinkapp.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import com.example.chargelinkapp.data.model.Station

/**
 * 导航工具类
 * 支持调用高德地图、百度地图、腾讯地图进行导航
 */
object NavigationHelper {
    
    /**
     * 启动导航到指定站点
     * 优先使用高德地图，如果没有安装则尝试其他地图应用
     */
    fun navigateToStation(context: Context, station: Station) {
        // 优先尝试高德地图
        if (openAmapNavigation(context, station)) {
            return
        }
        
        // 尝试百度地图
        if (openBaiduMapNavigation(context, station)) {
            return
        }
        
        // 尝试腾讯地图
        if (openTencentMapNavigation(context, station)) {
            return
        }
        
        // 如果都没有安装，使用浏览器打开高德地图网页版
        openWebNavigation(context, station)
    }
    
    /**
     * 打开高德地图导航
     */
    private fun openAmapNavigation(context: Context, station: Station): Boolean {
        try {
            if (!isPackageInstalled(context, "com.autonavi.minimap")) {
                return false
            }
            
            val intent = Intent(Intent.ACTION_VIEW)
            intent.addCategory(Intent.CATEGORY_DEFAULT)
            // 高德地图导航URL格式：androidamap://navi?sourceApplication=appname&lat=纬度&lon=经度&dev=0&style=2&poiname=目的地名称
            // 使用地址作为目的地名称，如果没有地址则使用站点名
            val destinationName = if (station.address.isNotBlank()) {
                Uri.encode(station.address)
            } else {
                Uri.encode(station.name)
            }
            val uri = Uri.parse("androidamap://navi?sourceApplication=ChargeLink&lat=${station.lat}&lon=${station.lng}&dev=0&style=2&poiname=$destinationName")
            intent.data = uri
            intent.setPackage("com.autonavi.minimap")
            
            // 检查Intent是否可以处理
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                return true
            }
        } catch (e: android.content.ActivityNotFoundException) {
            // 高德地图未安装或无法打开
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }
    
    /**
     * 打开百度地图导航
     */
    private fun openBaiduMapNavigation(context: Context, station: Station): Boolean {
        try {
            if (!isPackageInstalled(context, "com.baidu.BaiduMap")) {
                return false
            }
            
            val intent = Intent(Intent.ACTION_VIEW)
            intent.addCategory(Intent.CATEGORY_DEFAULT)
            // 百度地图导航URL格式：baidumap://map/navi?location=纬度,经度&coord_type=gcj02
            val uri = Uri.parse("baidumap://map/navi?location=${station.lat},${station.lng}&coord_type=gcj02")
            intent.data = uri
            intent.setPackage("com.baidu.BaiduMap")
            
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                return true
            }
        } catch (e: android.content.ActivityNotFoundException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }
    
    /**
     * 打开腾讯地图导航
     */
    private fun openTencentMapNavigation(context: Context, station: Station): Boolean {
        try {
            if (!isPackageInstalled(context, "com.tencent.map")) {
                return false
            }
            
            val intent = Intent(Intent.ACTION_VIEW)
            intent.addCategory(Intent.CATEGORY_DEFAULT)
            // 腾讯地图导航URL格式：qqmap://map/routeplan?type=drive&to=目的地名称&tocoord=纬度,经度
            // 使用地址作为目的地名称，如果没有地址则使用站点名
            val destinationName = if (station.address.isNotBlank()) {
                Uri.encode(station.address)
            } else {
                Uri.encode(station.name)
            }
            val uri = Uri.parse("qqmap://map/routeplan?type=drive&to=$destinationName&tocoord=${station.lat},${station.lng}")
            intent.data = uri
            intent.setPackage("com.tencent.map")
            
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                return true
            }
        } catch (e: android.content.ActivityNotFoundException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }
    
    /**
     * 使用网页版打开导航（兜底方案）
     */
    private fun openWebNavigation(context: Context, station: Station) {
        try {
            // 使用高德地图网页版
            // 使用地址作为目的地名称，如果没有地址则使用站点名
            val destinationName = if (station.address.isNotBlank()) {
                Uri.encode(station.address)
            } else {
                Uri.encode(station.name)
            }
            val uri = Uri.parse("https://uri.amap.com/navigation?to=${station.lng},${station.lat},$destinationName&mode=car&policy=1&src=mypage&coordinate=gaode&callnative=1")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "无法打开导航，请安装地图应用", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * 检查应用是否已安装
     */
    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }
    
    /**
     * 显示地图应用选择对话框（可选功能）
     */
    fun showMapChooser(context: Context, station: Station) {
        val mapApps = mutableListOf<Pair<String, String>>()
        
        // 检查已安装的地图应用
        if (isPackageInstalled(context, "com.autonavi.minimap")) {
            mapApps.add("高德地图" to "com.autonavi.minimap")
        }
        if (isPackageInstalled(context, "com.baidu.BaiduMap")) {
            mapApps.add("百度地图" to "com.baidu.BaiduMap")
        }
        if (isPackageInstalled(context, "com.tencent.map")) {
            mapApps.add("腾讯地图" to "com.tencent.map")
        }
        
        if (mapApps.isEmpty()) {
            openWebNavigation(context, station)
        } else if (mapApps.size == 1) {
            // 只有一个地图应用，直接打开
            openMapByPackage(context, station, mapApps[0].second)
        } else {
            // 多个地图应用，可以显示选择对话框
            // 这里简化处理，直接使用第一个（高德优先）
            openMapByPackage(context, station, mapApps[0].second)
        }
    }
    
    /**
     * 根据包名打开对应的地图应用
     */
    private fun openMapByPackage(context: Context, station: Station, packageName: String) {
        when (packageName) {
            "com.autonavi.minimap" -> openAmapNavigation(context, station)
            "com.baidu.BaiduMap" -> openBaiduMapNavigation(context, station)
            "com.tencent.map" -> openTencentMapNavigation(context, station)
        }
    }
}

