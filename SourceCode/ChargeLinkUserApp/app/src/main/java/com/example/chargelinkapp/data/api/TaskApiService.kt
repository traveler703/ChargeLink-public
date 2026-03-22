package com.example.chargelinkapp.data.api

import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.Task
import retrofit2.Response
import retrofit2.http.GET

/**
 * 任务相关的API接口
 * 定义与后端交互的接口方法
 */
interface TaskApiService {
    
    /**
     * 获取所有任务
     * GET /api/tasks
     * @return 返回任务列表的响应
     */
    @GET("api/tasks")
    suspend fun getAllTasks(): Response<ApiResponse<List<Task>>>
}
