package com.chargelink.worker.data.models

import com.google.gson.annotations.SerializedName

/**
 * 维修人员信息（API返回的数据模型）
 */
data class OperationStaff(
    @SerializedName("staffId")
    val staffId: Long,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("phoneNumber")
    val phoneNumber: String,
    
    @SerializedName("passwordHash")
    val passwordHash: String? = null,
    
    @SerializedName("employeeId")
    val employeeId: String,
    
    @SerializedName("assignedZone")
    val assignedZone: String? = null,
    
    @SerializedName("workStatus")
    val workStatus: String? = null,
    
    @SerializedName("currentLatitude")
    val currentLatitude: Double? = null,
    
    @SerializedName("currentLongitude")
    val currentLongitude: Double? = null,
    
    @SerializedName("avatarUrl")
    val avatarUrl: String? = null,
    
    @SerializedName("accountStatus")
    val accountStatus: String? = null,
    
    @SerializedName("lastLoginTime")
    val lastLoginTime: String? = null,
    
    @SerializedName("createdTime")
    val createdTime: String
) {
    /**
     * 转换为UserProfile
     */
    fun toUserProfile(): UserProfile {
        // 格式化入职时间，只显示日期部分（精确到天）
        val formattedDate = formatDateOnly(createdTime)
        
        return UserProfile(
            id = staffId.toString(),
            name = name,
            phone = phoneNumber,
            email = "", // API没有返回email字段
            employeeId = employeeId,
            joinDate = formattedDate
        )
    }

    /**
     * 格式化日期时间字符串，只保留日期部分（精确到天）
     * 输入格式：2025-11-25T11:04:02
     * 输出格式：2025-11-25
     */
    private fun formatDateOnly(dateTimeString: String): String {
        return if (dateTimeString.contains("T")) {
            // 如果包含T，取T之前的部分
            dateTimeString.substringBefore("T")
        } else {
            // 如果不包含T，直接返回（可能已经是日期格式）
            dateTimeString
        }
    }
}

