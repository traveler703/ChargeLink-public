package com.example.chargelinkapp.data.repository

import com.example.chargelinkapp.data.api.PlanApiService
import com.example.chargelinkapp.data.model.BatteryPlan
import com.example.chargelinkapp.data.model.ChargePlan
import com.example.chargelinkapp.data.model.Subscription
import com.example.chargelinkapp.data.model.PurchaseChargePlanRequest
import com.example.chargelinkapp.data.model.PurchaseChargePlanResponse
import com.example.chargelinkapp.data.model.PurchaseBatteryPlanRequest
import com.example.chargelinkapp.data.model.PurchaseBatteryPlanResponse
import com.example.chargelinkapp.data.model.TestPaymentOrderResponse
import com.example.chargelinkapp.data.model.TestPaymentOrderUrlResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 套餐数据仓库
 * 负责处理套餐相关的数据操作
 */
@Singleton
class PlanRepository @Inject constructor(
    private val planApiService: PlanApiService
) {
    
    /**
     * 获取推荐套餐
     * @param planType 套餐类型，可选值：null(全部)、"charge"(充电)、"battery"(换电)
     * @return 套餐列表，如果失败返回错误Result
     */
    suspend fun getRecommendedPlans(
        planType: String? = null
    ): Result<Pair<List<ChargePlan>, List<BatteryPlan>>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = planApiService.getRecommendedPlans(
                    status = "active",
                    planType = planType
                )
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200 && apiResponse.data != null) {
                        val chargePlans = apiResponse.data.chargePlans ?: emptyList()
                        val batteryPlans = apiResponse.data.batteryPlans ?: emptyList()
                        Result.success(chargePlans to batteryPlans)
                    } else {
                        Result.failure(
                            Exception("API返回错误: ${apiResponse?.message ?: "未知错误"}")
                        )
                    }
                } else {
                    Result.failure(
                        Exception("网络请求失败: ${response.code()} ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * 获取用户活跃订阅
     * @param userId 用户ID
     * @return 订阅列表，如果失败返回错误Result
     */
    suspend fun getActiveSubscriptions(
        userId: Long
    ): Result<List<Subscription>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = planApiService.getActiveSubscriptions(userId)
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200 && apiResponse.data != null) {
                        Result.success(apiResponse.data)
                    } else {
                        Result.failure(
                            Exception("API返回错误: ${apiResponse?.message ?: "未知错误"}")
                        )
                    }
                } else {
                    Result.failure(
                        Exception("网络请求失败: ${response.code()} ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * 购买充电套餐
     * @param userId 用户ID
     * @param chargePlanId 充电套餐ID
     * @return 购买响应，包含支付订单字符串
     */
    suspend fun purchaseChargePlan(
        userId: Long,
        chargePlanId: Long
    ): Result<PurchaseChargePlanResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val request = PurchaseChargePlanRequest(userId, chargePlanId)
                val response = planApiService.purchaseChargePlan(request)
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200 && apiResponse.data != null) {
                        Result.success(apiResponse.data)
                    } else {
                        Result.failure(
                            Exception("API返回错误: ${apiResponse?.message ?: "未知错误"}")
                        )
                    }
                } else {
                    Result.failure(
                        Exception("网络请求失败: ${response.code()} ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * 购买换电套餐
     * @param userId 用户ID
     * @param batteryPlanId 换电套餐ID
     * @return 购买响应，包含支付订单字符串
     */
    suspend fun purchaseBatteryPlan(
        userId: Long,
        batteryPlanId: Long
    ): Result<PurchaseBatteryPlanResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val request = PurchaseBatteryPlanRequest(userId, batteryPlanId)
                val response = planApiService.purchaseBatteryPlan(request)
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200 && apiResponse.data != null) {
                        Result.success(apiResponse.data)
                    } else {
                        Result.failure(
                            Exception("API返回错误: ${apiResponse?.message ?: "未知错误"}")
                        )
                    }
                } else {
                    Result.failure(
                        Exception("网络请求失败: ${response.code()} ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * 获取测试支付订单（0.01元）
     * 用于测试支付功能，直接返回0.01元的测试订单字符串
     * @return 测试订单响应，包含支付订单字符串
     */
    suspend fun getTestPaymentOrder(): Result<TestPaymentOrderResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = planApiService.getTestPaymentOrder()
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200 && apiResponse.data != null) {
                        Result.success(apiResponse.data)
                    } else {
                        Result.failure(
                            Exception("API返回错误: ${apiResponse?.message ?: "未知错误"}")
                        )
                    }
                } else {
                    Result.failure(
                        Exception("网络请求失败: ${response.code()} ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * 获取测试支付URL（H5支付，可在浏览器打开）
     * 用于测试支付功能，返回可以在浏览器中打开的H5支付URL
     * @return 测试订单URL响应，包含支付URL
     */
    suspend fun getTestPaymentOrderUrl(): Result<TestPaymentOrderUrlResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = planApiService.getTestPaymentOrderUrl()
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.code == 200 && apiResponse.data != null) {
                        Result.success(apiResponse.data)
                    } else {
                        Result.failure(
                            Exception("API返回错误: ${apiResponse?.message ?: "未知错误"}")
                        )
                    }
                } else {
                    Result.failure(
                        Exception("网络请求失败: ${response.code()} ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}

