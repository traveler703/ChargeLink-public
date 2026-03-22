package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("code")
    val code: Int = 200,

    @SerializedName("msg")           // 后端返回的是 "msg"，不是 "message"
    val message: String = "success",

    @SerializedName("data")
    val data: T? = null
) {
    val isSuccess: Boolean
        get() = code == 200
}