package com.example.chargelinkapp.data.repository

import com.example.chargelinkapp.data.api.FeedbackApiService
import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.Feedback
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 反馈数据仓库
 * 处理反馈相关的数据操作
 */
@Singleton
class FeedbackRepository @Inject constructor(
    private val feedbackApiService: FeedbackApiService
) {
    
    /**
     * 上传反馈图片
     * @param imageFile 图片文件
     * @return 上传成功后的图片URL
     */
    suspend fun uploadFeedbackImage(imageFile: File): Result<String> {
        return try {
            val requestBody = imageFile.asRequestBody("image/*".toMediaType())
            val filePart = MultipartBody.Part.createFormData("file", imageFile.name, requestBody)
            val folderPart = "feedback".toRequestBody("text/plain".toMediaType())
            
            val uploadResponse = feedbackApiService.uploadFile(folderPart, filePart)
            if (!uploadResponse.isSuccessful || uploadResponse.body() == null) {
                return Result.failure(Exception("图片上传失败: ${uploadResponse.code()} ${uploadResponse.message()}"))
            }
            
            val uploadApiResponse = uploadResponse.body()!!
            if (!uploadApiResponse.isSuccess || uploadApiResponse.data == null) {
                return Result.failure(Exception(uploadApiResponse.message ?: "图片上传失败"))
            }
            
            val imageUrl = uploadApiResponse.data!!["url"]
            if (imageUrl.isNullOrEmpty()) {
                return Result.failure(Exception("获取图片URL失败"))
            }
            
            Result.success(imageUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 提交用户反馈
     * @param userId 用户ID
     * @param feedbackType 反馈类型
     * @param title 反馈标题
     * @param description 反馈描述
     * @param contactInfo 联系方式（可选）
     * @param imageUrls 图片URL列表（可选）
     * @return 提交结果的Flow
     */
    suspend fun submitFeedback(
        userId: Long,
        feedbackType: String,
        title: String,
        description: String,
        contactInfo: String? = null,
        imageUrls: String? = null,
        orderNo: String? = null
    ): Flow<Result<Boolean>> = flow {
        try {
            val response = feedbackApiService.submitFeedback(
                userId, feedbackType, title, description, contactInfo, imageUrls, orderNo
            )

            if (response.isSuccessful) {
                val body = response.body()
                if (body?.code == 200) {
                    emit(Result.success(true))
                } else {
                    val errorMsg = body?.message ?: "提交失败"
                    emit(Result.failure(Exception(errorMsg)))
                }
            } else {
                emit(Result.failure(Exception("提交失败(${response.code()})")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    /**
     * 获取用户的反馈列表
     * @param userId 用户ID
     * @return 反馈列表的Flow
     */
    suspend fun getUserFeedbacks(userId: Long): Flow<Result<List<Feedback>>> = flow {
        try {
            val response = feedbackApiService.getUserFeedbacks(userId)
            
            if (response.isSuccessful && response.body()?.code == 200) {
                val feedbacks = response.body()?.data ?: emptyList()
                emit(Result.success(feedbacks))
            } else {
                val errorMsg = response.body()?.message ?: "获取反馈列表失败"
                emit(Result.failure(Exception(errorMsg)))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    /**
     * 根据订单号查询反馈
     * @param orderNo 订单编号
     * @return 反馈列表的Flow
     */
    suspend fun getFeedbacksByOrderNo(orderNo: String): Flow<Result<List<Feedback>>> = flow {
        try {
            val response = feedbackApiService.getFeedbacksByOrderNo(orderNo)
            
            if (response.isSuccessful && response.body()?.code == 200) {
                val feedbacks = response.body()?.data ?: emptyList()
                emit(Result.success(feedbacks))
            } else {
                val errorMsg = response.body()?.message ?: "查询反馈失败"
                emit(Result.failure(Exception(errorMsg)))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}