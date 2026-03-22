package com.example.chargelinkapp.data.repository

import com.example.chargelinkapp.data.api.OrderApiService
import com.example.chargelinkapp.data.model.Order
import com.example.chargelinkapp.data.model.OrderSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 订单数据仓库
 * 处理订单相关的数据操作
 */
@Singleton
class OrderRepository @Inject constructor(
    private val orderApiService: OrderApiService
) {
    
    /**
     * 获取用户订单列表（完整数据）
     * @param userId 用户ID
     * @param orderStatus 订单状态筛选，可选
     * @param serviceType 服务类型筛选，可选
     * @return Flow<Result<List<Order>>>
     */
    fun getOrders(
        userId: Long,
        orderStatus: String? = null,
        serviceType: String? = null
    ): Flow<Result<List<Order>>> = flow {
        try {
            val response = orderApiService.getOrders(userId, orderStatus, serviceType)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.code == 200) {
                    emit(Result.success(apiResponse.data ?: emptyList()))
                } else {
                    emit(Result.failure(Exception(apiResponse.message ?: "获取订单失败")))
                }
            } else {
                emit(Result.failure(Exception("网络请求失败: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    /**
     * 获取用户订单列表摘要（轻量级，推荐使用）
     * 只包含列表页展示所需的基本信息，提升加载性能
     * @param userId 用户ID
     * @param orderStatus 订单状态筛选，可选
     * @param serviceType 服务类型筛选，可选
     * @return Flow<Result<List<OrderSummary>>>
     */
    fun getOrderListSummary(
        userId: Long,
        orderStatus: String? = null,
        serviceType: String? = null
    ): Flow<Result<List<OrderSummary>>> = flow {
        try {
            val response = orderApiService.getOrderListSummary(userId, orderStatus, serviceType)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.code == 200) {
                    emit(Result.success(apiResponse.data ?: emptyList()))
                } else {
                    emit(Result.failure(Exception(apiResponse.message ?: "获取订单列表失败")))
                }
            } else {
                emit(Result.failure(Exception("网络请求失败: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    /**
     * 获取订单详情
     * @param orderId 订单ID（格式化的订单ID，如 C2025112400000028）
     * @return Flow<Result<Order>>
     */
    fun getOrderDetail(orderId: String): Flow<Result<Order>> = flow {
        try {
            val response = orderApiService.getOrderDetail(orderId)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.code == 200 && apiResponse.data != null) {
                    emit(Result.success(apiResponse.data))
                } else {
                    emit(Result.failure(Exception(apiResponse.message ?: "获取订单详情失败")))
                }
            } else {
                emit(Result.failure(Exception("网络请求失败: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
