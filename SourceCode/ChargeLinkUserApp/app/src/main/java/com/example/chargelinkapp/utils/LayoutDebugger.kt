package com.example.chargelinkapp.utils

import android.util.Log

/**
 * 布局调试工具
 * 用于帮助识别和解决布局问题
 */
object LayoutDebugger {
    private const val TAG = "LayoutDebug"
    
    /**
     * 记录布局信息
     */
    fun logLayoutInfo(name: String, width: Int, height: Int) {
        Log.d(TAG, "$name - Size: ${width}x${height}px")
    }
    
    /**
     * 记录布局警告
     */
    fun logLayoutWarning(name: String, message: String) {
        Log.w(TAG, "$name - WARNING: $message")
    }
    
    /**
     * 检查并报告潜在的布局问题
     */
    fun checkLayoutIssues(name: String, width: Int, height: Int) {
        if (width == 0 || height == 0) {
            Log.w(TAG, "$name - WARNING: Zero dimension detected!")
        }
        
        if (width < 100 || height < 100) {
            Log.w(TAG, "$name - WARNING: Very small dimensions (${width}x${height})!")
        }
    }
}