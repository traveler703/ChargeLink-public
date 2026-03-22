package com.example.chargelinkapp.data.api

import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.BatterySlotInfo
import com.example.chargelinkapp.data.model.SwapOrder
import retrofit2.Response
import retrofit2.http.*

/**
 * 电池和换电相关API接口
 */
interface BatteryApiService {
    
    /**
     * 取出电池
     * POST /api/batteries/take-from-slot?userId={userId}&slotId={slotId}
     */
    @POST("api/batteries/take-from-slot")
    suspend fun takeBatteryFromSlot(
        @Query("userId") userId: Long,
        @Query("slotId") slotId: Long
    ): Response<ApiResponse<SwapOrder>>
    
    /**
     * 归还电池
     * POST /api/batteries/return-to-slot?userId={userId}&slotId={slotId}&batteryId={batteryId}
     */
    @POST("api/batteries/return-to-slot")
    suspend fun returnBatteryToSlot(
        @Query("userId") userId: Long,
        @Query("slotId") slotId: Long,
        @Query("batteryId") batteryId: Long
    ): Response<ApiResponse<SwapOrder>>
    
    /**
     * 根据换电柜ID获取槽位信息
     * GET /api/battery-swap-cabinets/{cabinetId}/slots
     */
    @GET("api/battery-swap-cabinets/{cabinetId}/slots")
    suspend fun getSlotsByCabinetId(
        @Path("cabinetId") cabinetId: Long
    ): Response<ApiResponse<List<BatterySlotInfo>>>
    
    /**
     * 根据用户ID获取换电订单
     * GET /api/swap-orders/user/{userId}
     */
    @GET("api/swap-orders/user/{userId}")
    suspend fun getSwapOrdersByUserId(
        @Path("userId") userId: Long
    ): Response<ApiResponse<List<SwapOrder>>>
    
    /**
     * 根据订单ID获取换电订单信息
     * GET /api/swap-orders/{orderId}
     */
    @GET("api/swap-orders/{orderId}")
    suspend fun getSwapOrderById(
        @Path("orderId") orderId: Long
    ): Response<ApiResponse<SwapOrder>>
    
    /**
     * 根据换电柜ID获取换电柜信息
     * GET /api/battery-swap-cabinets/{deviceId}
     */
    @GET("api/battery-swap-cabinets/{deviceId}")
    suspend fun getBatterySwapCabinetById(
        @Path("deviceId") deviceId: Long
    ): Response<ApiResponse<com.example.chargelinkapp.data.model.BatterySwapCabinetNetworkModel>>
}

