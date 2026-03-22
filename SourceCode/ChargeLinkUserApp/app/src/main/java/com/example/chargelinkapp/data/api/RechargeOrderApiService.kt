package com.example.chargelinkapp.data.api

import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.RechargeOrder
import retrofit2.Response
import retrofit2.http.*

/**
 * 充电订单相关API接口
 */
interface RechargeOrderApiService {
    
    /**
     * 开始充电
     * POST /api/recharge-orders/start?userId={userId}&pileId={pileId}
     */
    @POST("api/recharge-orders/start")
    suspend fun startRecharge(
        @Query("userId") userId: Long,
        @Query("pileId") pileId: Long
    ): Response<ApiResponse<String>>
    
    /**
     * 根据用户ID获取充电订单
     * GET /api/recharge-orders/user/{userId}
     */
    @GET("api/recharge-orders/user/{userId}")
    suspend fun getOrdersByUserId(
        @Path("userId") userId: Long
    ): Response<ApiResponse<List<RechargeOrder>>>
    
    /**
     * 结束充电
     * PUT /api/recharge-orders/{orderId}/end
     */
    @PUT("api/recharge-orders/{orderId}/end")
    suspend fun endRecharge(
        @Path("orderId") orderId: Long
    ): Response<ApiResponse<String>>
    
    /**
     * 支付充电订单
     * POST /api/recharge-orders/pay?userId={userId}&orderId={orderId}
     * 返回支付宝H5支付URL
     */
    @POST("api/recharge-orders/pay")
    suspend fun payOrder(
        @Query("userId") userId: Long,
        @Query("orderId") orderId: Long
    ): Response<ApiResponse<com.example.chargelinkapp.data.model.RechargePaymentResponse>>
    
    /**
     * 根据订单ID获取充电订单详情
     * GET /api/recharge-orders/{orderId}
     */
    @GET("api/recharge-orders/{orderId}")
    suspend fun getOrderById(
        @Path("orderId") orderId: Long
    ): Response<ApiResponse<RechargeOrder>>
}

