package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 反馈数据模型
 * 对应后端Feedback实体
 */
data class Feedback(
    @SerializedName("feedbackId")
    val feedbackId: Long?,
    
    @SerializedName("userId")
    val userId: Long?,
    
    @SerializedName("rechargeOrderId")
    val rechargeOrderId: Long?,
    
    @SerializedName("swapOrderId")
    val swapOrderId: Long?,
    
    @SerializedName("orderNo")
    val orderNo: String?,
    
    @SerializedName("feedbackType")
    val feedbackType: String?,
    
    @SerializedName("title")
    val title: String?,
    
    @SerializedName("description")
    val description: String?,
    
    @SerializedName("imageUrls")
    val imageUrls: String?,
    
    @SerializedName("contactInfo")
    val contactInfo: String?,
    
    @SerializedName("status")
    val status: String?,
    
    @SerializedName("adminNotes")
    val adminNotes: String?,
    
    @SerializedName("userRating")
    val userRating: Double?,
    
    @SerializedName("userFollowup")
    val userFollowup: String?,
    
    @SerializedName("createdTime")
    val createdTime: String?,
    
    @SerializedName("resolvedTime")
    val resolvedTime: String?
) {
    companion object {
        /**
         * 反馈类型常量
         */
        const val FEEDBACK_TYPE_COMPLAINT = "complaint"
        const val FEEDBACK_TYPE_SUGGESTION = "suggestion"
        const val FEEDBACK_TYPE_MALFUNCTION = "malfunction"
        const val FEEDBACK_TYPE_OTHER = "other"
        
        /**
         * 反馈状态常量
         */
        const val STATUS_PENDING = "pending"
        const val STATUS_PROCESSING = "processing"
        const val STATUS_RESOLVED = "resolved"
    }
}