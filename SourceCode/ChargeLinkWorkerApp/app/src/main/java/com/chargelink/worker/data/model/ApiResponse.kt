package com.chargelink.worker.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("code")
    val code: Int = 200,

    @SerializedName("msg")
    val message: String = "success",

    @SerializedName("data")
    val data: T? = null
) {
    val isSuccess: Boolean
        get() = code == 200
}

