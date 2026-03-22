package com.example.chargelinkapp.data.api

import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.RecommendedPlansResponse
import com.example.chargelinkapp.data.model.Subscription
import com.example.chargelinkapp.data.model.PurchaseChargePlanRequest
import com.example.chargelinkapp.data.model.PurchaseChargePlanResponse
import com.example.chargelinkapp.data.model.PurchaseBatteryPlanRequest
import com.example.chargelinkapp.data.model.PurchaseBatteryPlanResponse
import com.example.chargelinkapp.data.model.TestPaymentOrderResponse
import com.example.chargelinkapp.data.model.TestPaymentOrderUrlResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * 套餐相关API接口
 */
interface PlanApiService {
    
    /**
     * 获取推荐套餐
     * GET /api/plans/recommended?status=active&planType={planType}
     * 
     * @param status 套餐状态，固定为 "active"
     * @param planType 套餐类型，可选值：null(全部)、"charge"(充电)、"battery"(换电)
     */
    @GET("api/plans/recommended")
    suspend fun getRecommendedPlans(
        @Query("status") status: String = "active",
        @Query("planType") planType: String? = null
    ): Response<ApiResponse<RecommendedPlansResponse>>
    
    /**
     * 获取用户活跃订阅
     * GET /api/subscriptions/active?userId={userId}
     * 
     * @param userId 用户ID
     */
    @GET("api/subscriptions/active")
    suspend fun getActiveSubscriptions(
        @Query("userId") userId: Long
    ): Response<ApiResponse<List<Subscription>>>

    /**
     * 购买充电套餐
     * POST /api/subscriptions/charge-plans/purchase
     */
    @POST("api/subscriptions/charge-plans/purchase")
    suspend fun purchaseChargePlan(
        @Body request: PurchaseChargePlanRequest
    ): Response<ApiResponse<PurchaseChargePlanResponse>>

    /**
     * 购买换电套餐
     * POST /api/subscriptions/battery-plans/purchase
     */
    @POST("api/subscriptions/battery-plans/purchase")
    suspend fun purchaseBatteryPlan(
        @Body request: PurchaseBatteryPlanRequest
    ): Response<ApiResponse<PurchaseBatteryPlanResponse>>

    /**
     * 获取测试支付订单（0.01元）
     * GET /api/payment/test-order
     * 用于测试支付功能，直接返回0.01元的测试订单字符串
     */
    @GET("api/payment/test-order")
    suspend fun getTestPaymentOrder(): Response<ApiResponse<TestPaymentOrderResponse>>
    
    /**
     * 获取测试支付URL（H5支付，可在浏览器打开）
     * GET /api/payment/test-order-url
     * 用于测试支付功能，返回可以在浏览器中打开的H5支付URL
     */
    @GET("api/payment/test-order-url")
    suspend fun getTestPaymentOrderUrl(): Response<ApiResponse<TestPaymentOrderUrlResponse>>
}

