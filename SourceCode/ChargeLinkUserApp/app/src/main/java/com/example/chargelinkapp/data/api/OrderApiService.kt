package com.example.chargelinkapp.data.api

import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.Order
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

import com.example.chargelinkapp.data.model.OrderSummary
import retrofit2.http.Path

/**
 * 订单相关API接口
 */
interface OrderApiService {
    
    /**
     * 获取用户订单列表（完整数据，包含详情信息）
     * GET /api/orders?userId={userId}&orderStatus={orderStatus}&serviceType={serviceType}
     * 
     * 注意：此接口返回完整数据，数据量较大。建议使用 getOrderListSummary 接口获取轻量级列表数据。
     * 
     * @param userId 用户ID（必需）
     * @param orderStatus 订单状态筛选，可选值：charging(进行中)、pending_payment(等待支付)、completed(已完成)，不传或传空表示全部
     * @param serviceType 服务类型筛选，可选值：swap(换电)、recharge(充电)，不传或传空表示全部
     */
    @GET("api/orders")
    suspend fun getOrders(
        @Query("userId") userId: Long,
        @Query("orderStatus") orderStatus: String? = null,
        @Query("serviceType") serviceType: String? = null
    ): Response<ApiResponse<List<Order>>>

    /**
     * 获取用户订单列表摘要（轻量级，只包含列表页需要的字段）
     * GET /api/orders/summary?userId={userId}&orderStatus={orderStatus}&serviceType={serviceType}
     * 
     * 此接口专为提升列表加载性能而设计，减少数据传输量。
     * 
     * @param userId 用户ID（必需）
     * @param orderStatus 订单状态筛选，可选值：charging(进行中)、pending_payment(等待支付)、completed(已完成)，不传或传空表示全部
     * @param serviceType 服务类型筛选，可选值：swap(换电)、recharge(充电)，不传或传空表示全部
     */
    @GET("api/orders/summary")
    suspend fun getOrderListSummary(
        @Query("userId") userId: Long,
        @Query("orderStatus") orderStatus: String? = null,
        @Query("serviceType") serviceType: String? = null
    ): Response<ApiResponse<List<OrderSummary>>>

    /**
     * 获取订单详情（根据订单ID）
     * GET /api/orders/{orderId}
     * 
     * @param orderId 订单ID（格式化的订单ID，如 C2025112400000028 或 S2025112400000029）
     */
    @GET("api/orders/{orderId}")
    suspend fun getOrderDetail(
        @Path("orderId") orderId: String
    ): Response<ApiResponse<Order>>
}

