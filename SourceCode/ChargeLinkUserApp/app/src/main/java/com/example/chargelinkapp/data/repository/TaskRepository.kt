package com.example.chargelinkapp.data.repository

import com.example.chargelinkapp.data.api.TaskApiService
import com.example.chargelinkapp.data.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 任务数据仓库
 * 负责处理任务相关的数据操作
 */
@Singleton
class TaskRepository @Inject constructor(
    private val taskApiService: TaskApiService
) {
    
    /**
     * 获取所有任务
     * @return 任务列表，如果失败返回空列表
     */
    suspend fun getAllTasks(): Result<List<Task>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = taskApiService.getAllTasks()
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
