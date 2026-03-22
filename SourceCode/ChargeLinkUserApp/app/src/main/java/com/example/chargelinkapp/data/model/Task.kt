package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Task数据模型 - 与后端API返回的数据结构匹配
 */
data class Task(
    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("name")          // 改为 name，与后端一致
    val name: String? = null,

    @SerializedName("completed")    // 改为 completed，与后端一致
    val completed: Boolean? = null
)