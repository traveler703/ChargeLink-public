package com.chargelink.worker.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import com.chargelink.worker.data.models.Station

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
            // lat and lng adapted to latitude and longitude
            val uri = Uri.parse("androidamap://navi?sourceApplication=ChargeLinkWorker&lat=${station.latitude}&lon=${station.longitude}&dev=0&style=2&poiname=$destinationName")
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
            val uri = Uri.parse("baidumap://map/navi?location=${station.latitude},${station.longitude}&coord_type=gcj02")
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
            val uri = Uri.parse("qqmap://map/routeplan?type=drive&to=$destinationName&tocoord=${station.latitude},${station.longitude}")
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
            val uri = Uri.parse("https://uri.amap.com/navigation?to=${station.longitude},${station.latitude},$destinationName&mode=car&policy=1&src=mypage&coordinate=gaode&callnative=1")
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
}
