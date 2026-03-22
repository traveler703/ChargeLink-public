package com.example.chargelinkapp.data.api

import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.ChargingPileNetworkModel
import com.example.chargelinkapp.data.model.BatterySwapCabinetNetworkModel
import com.example.chargelinkapp.data.model.SlotNetworkModel
import com.example.chargelinkapp.data.model.BatteryDetail
import com.example.chargelinkapp.data.model.StationNetworkModel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * 站点详情相关 API
 */
interface StationDetailApiService {

    /**
     * 根据站点ID获取充电桩
     * GET /api/charging-stations/{stationId}/charging-piles
     */
    @GET("api/charging-stations/{stationId}/charging-piles")
    suspend fun getChargingPilesByStationId(
        @Path("stationId") stationId: Long
    ): Response<ApiResponse<List<ChargingPileNetworkModel>>>

    /**
     * 根据站点ID获取换电柜
     * GET /api/charging-stations/{stationId}/battery-swap-cabinets
     */
    @GET("api/charging-stations/{stationId}/battery-swap-cabinets")
    suspend fun getBatterySwapCabinetsByStationId(
        @Path("stationId") stationId: Long
    ): Response<ApiResponse<List<BatterySwapCabinetNetworkModel>>>

    /**
     * 根据换电柜ID获取槽位
     * GET /api/battery-swap-cabinets/{cabinetId}/slots
     */
    @GET("api/battery-swap-cabinets/{cabinetId}/slots")
    suspend fun getSlotsByCabinetId(
        @Path("cabinetId") cabinetId: Long
    ): Response<ApiResponse<List<SlotNetworkModel>>>

    /**
     * 获取槽位当前存放的电池ID
     * GET /api/slots/{slotId}/battery-id
     */
    @GET("api/slots/{slotId}/battery-id")
    suspend fun getBatteryIdBySlotId(
        @Path("slotId") slotId: Long
    ): Response<ApiResponse<Long>>
    
    /**
     * 根据站点ID获取站点信息
     * GET /api/charging-stations/{stationId}
     */
    @GET("api/charging-stations/{stationId}")
    suspend fun getChargingStationById(
        @Path("stationId") stationId: Long
    ): Response<ApiResponse<com.example.chargelinkapp.data.model.StationNetworkModel>>

    /**
     * 根据电池ID获取电池详情
     * GET /api/batteries/{batteryId}
     */
    @GET("api/batteries/{batteryId}")
    suspend fun getBatteryById(
        @Path("batteryId") batteryId: Long
    ): Response<ApiResponse<BatteryDetail>>
}


