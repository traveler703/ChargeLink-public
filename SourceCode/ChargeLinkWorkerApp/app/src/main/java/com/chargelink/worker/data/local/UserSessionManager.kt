package com.chargelink.worker.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * 用户会话管理工具类
 * 用于保存和获取当前登录用户的staffId等信息
 */
class UserSessionManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "ChargeLinkWorkerPrefs"
        private const val KEY_STAFF_ID = "staff_id"
        private const val KEY_PHONE_NUMBER = "phone_number"
    }

    /**
     * 保存staffId
     */
    fun saveStaffId(staffId: Long) {
        sharedPreferences.edit().putLong(KEY_STAFF_ID, staffId).apply()
    }

    /**
     * 获取staffId
     */
    fun getStaffId(): Long? {
        val staffId = sharedPreferences.getLong(KEY_STAFF_ID, -1L)
        return if (staffId == -1L) null else staffId
    }

    /**
     * 保存手机号
     */
    fun savePhoneNumber(phoneNumber: String) {
        sharedPreferences.edit().putString(KEY_PHONE_NUMBER, phoneNumber).apply()
    }

    /**
     * 获取手机号
     */
    fun getPhoneNumber(): String? {
        return sharedPreferences.getString(KEY_PHONE_NUMBER, null)
    }

    /**
     * 清除所有会话信息
     */
    fun clearSession() {
        sharedPreferences.edit().clear().apply()
    }
}

