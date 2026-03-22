package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

data class UserDto(
    @SerializedName("id")
    val id: Long?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("level")
    val level: String?,
    @SerializedName("createTime")
    val createTime: String?,
    @SerializedName("avatarUrl")
    val avatarUrl: String?,
    @SerializedName("currentPoints")
    val currentPoints: BigDecimal?
)

