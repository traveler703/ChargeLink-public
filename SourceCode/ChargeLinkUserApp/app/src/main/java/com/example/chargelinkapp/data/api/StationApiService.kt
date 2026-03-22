package com.example.chargelinkapp.data.api

import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.StationNetworkModel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * 充电站相关 API
 */
interface StationApiService {

    /**
     * 获取附近充电站
     */
    @GET("api/charging-stations/nearby")
    suspend fun getNearbyStations(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius") radius: Int
    ): Response<ApiResponse<List<StationNetworkModel>>>

    /**
     * 搜索充电站
     * 根据充电站名称或地址进行相似度匹配搜索
     * @param keyword 搜索关键词（必填，可以是充电站名称或地址的全部或部分内容）
     */
    @GET("api/charging-stations/search")
    suspend fun searchChargingStations(
        @Query("keyword") keyword: String
    ): Response<ApiResponse<List<StationNetworkModel>>>
}

