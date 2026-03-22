package com.example.chargelinkapp.utils

import android.content.Context
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 屏幕适配工具类
 * 用于处理不同屏幕尺寸和密度的适配问题
 */
object ScreenUtils {
    
    /**
     * 获取屏幕高度（像素）
     */
    fun getScreenHeightPixels(context: Context): Int {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        return displayMetrics.heightPixels
    }
    
    /**
     * 获取屏幕宽度（像素）
     */
    fun getScreenWidthPixels(context: Context): Int {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        return displayMetrics.widthPixels
    }
    
    /**
     * 获取屏幕密度
     */
    fun getScreenDensity(context: Context): Float {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        return displayMetrics.density
    }
    
    /**
     * 获取状态栏高度（像素）
     */
    fun getStatusBarHeight(context: Context): Int {
        var statusBarHeight = 0
        val resourceId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        if (resourceId > 0) {
            statusBarHeight = context.resources.getDimensionPixelSize(resourceId)
        }
        return statusBarHeight
    }
    
    /**
     * 获取导航栏高度（像素）
     */
    fun getNavigationBarHeight(context: Context): Int {
        var navigationBarHeight = 0
        val resourceId = context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
        if (resourceId > 0) {
            navigationBarHeight = context.resources.getDimensionPixelSize(resourceId)
        }
        return navigationBarHeight
    }
    
    /**
     * 计算可用的屏幕高度（去除状态栏和导航栏）
     */
    fun getAvailableScreenHeight(context: Context): Int {
        val totalHeight = getScreenHeightPixels(context)
        val statusBarHeight = getStatusBarHeight(context)
        val navigationBarHeight = getNavigationBarHeight(context)
        return totalHeight - statusBarHeight - navigationBarHeight
    }
    
    /**
     * 根据屏幕尺寸计算合适的地图高度
     */
    fun calculateMapHeight(context: Context, minHeightDp: Int = 300, maxHeightDp: Int = 600): Int {
        val availableHeightPixels = getAvailableScreenHeight(context)
        val density = getScreenDensity(context)
        val availableHeightDp = availableHeightPixels / density
        
        // 考虑到顶部应用栏等控件的高度（大约200dp）
        val usableHeightDp = availableHeightDp - 200
        
        // 返回合适的高度，在最小和最大高度之间
        return when {
            usableHeightDp < minHeightDp -> minHeightDp
            usableHeightDp > maxHeightDp -> maxHeightDp
            else -> usableHeightDp.toInt()
        }.dp.value.toInt()
    }
}

/**
 * Compose函数中获取屏幕信息的便捷方法
 */
@Composable
fun rememberScreenInfo(): ScreenInfo {
    val context = LocalContext.current
    val density = LocalDensity.current
    
    return ScreenInfo(
        screenHeightPixels = ScreenUtils.getScreenHeightPixels(context),
        screenWidthPixels = ScreenUtils.getScreenWidthPixels(context),
        statusBarHeightPixels = ScreenUtils.getStatusBarHeight(context),
        navigationBarHeightPixels = ScreenUtils.getNavigationBarHeight(context),
        availableHeightPixels = ScreenUtils.getAvailableScreenHeight(context),
        density = density.density
    )
}

data class ScreenInfo(
    val screenHeightPixels: Int,
    val screenWidthPixels: Int,
    val statusBarHeightPixels: Int,
    val navigationBarHeightPixels: Int,
    val availableHeightPixels: Int,
    val density: Float
) {
    val screenHeightDp: Dp
        get() = (screenHeightPixels / density).dp
    
    val screenWidthDp: Dp
        get() = (screenWidthPixels / density).dp
    
    val statusBarHeightDp: Dp
        get() = (statusBarHeightPixels / density).dp
    
    val navigationBarHeightDp: Dp
        get() = (navigationBarHeightPixels / density).dp
    
    val availableHeightDp: Dp
        get() = (availableHeightPixels / density).dp
}