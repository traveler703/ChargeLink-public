package com.example.chargelinkapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 后端返回的站点数据结构
 */
data class StationNetworkModel(
    @SerializedName("stationId")
    val stationId: Int,
    @SerializedName("stationName")
    val stationName: String?,
    @SerializedName("locationAddress")
    val locationAddress: String?,
    @SerializedName("country")
    val country: String?,
    @SerializedName("province")
    val province: String?,
    @SerializedName("district")
    val district: String?,
    @SerializedName("gpsCoordinates")
    val gpsCoordinates: String?,
    @SerializedName("stationType")
    val stationType: String?,
    @SerializedName("status")
    val status: String?,
    @SerializedName("operationHours")
    val operationHours: String?,
    @SerializedName("contactPhone")
    val contactPhone: String?,
    @SerializedName("createdTime")
    val createdTime: String?,
    @SerializedName("lastUpdated")
    val lastUpdated: String?
)

