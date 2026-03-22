package com.example.chargelinkapp.data.api

import com.example.chargelinkapp.data.model.ApiResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import okhttp3.MultipartBody

/**
 * 反馈相关的API接口
 * 定义与后端交互的接口方法
 */
interface FeedbackApiService {
    
    /**
     * 上传文件到服务器（用于反馈图片上传）
     * @param folder 存储文件夹（例如 "feedback"）
     * @param file 要上传的文件
     * @return 上传后的文件信息，包含 url
     */
    @Multipart
    @POST("api/files/upload")
    suspend fun uploadFile(
        @Part("folder") folder: okhttp3.RequestBody,
        @Part file: MultipartBody.Part
    ): Response<ApiResponse<Map<String, String>>>
    
    /**
     * 提交用户反馈
     * POST /api/feedbacks/submit
     * @param userId 用户ID
     * @param feedbackType 反馈类型
     * @param title 反馈标题
     * @param description 反馈描述
     * @param contactInfo 联系方式（可选）
     * @param imageUrls 图片URL列表（可选，逗号分隔的URL字符串）
     * @return 返回提交结果的响应
     */
    @FormUrlEncoded
    @POST("api/feedbacks/submit")
    suspend fun submitFeedback(
        @Field("userId") userId: Long,
        @Field("feedbackType") feedbackType: String,
        @Field("title") title: String,
        @Field("description") description: String,
        @Field("contactInfo") contactInfo: String?,
        @Field("imageUrls") imageUrls: String?,
        @Field("orderNo") orderNo: String?
    ): Response<ApiResponse<String>>
    
    /**
     * 获取用户的反馈列表
     * GET /api/users/{userId}/feedbacks
     * @param userId 用户ID
     * @return 返回用户反馈列表的响应
     */
    @GET("api/users/{userId}/feedbacks")
    suspend fun getUserFeedbacks(
        @Path("userId") userId: Long
    ): Response<ApiResponse<List<com.example.chargelinkapp.data.model.Feedback>>>
    
    /**
     * 根据订单号查询反馈
     * GET /api/feedbacks/order-no?orderNo={orderNo}
     * @param orderNo 订单编号
     * @return 返回反馈列表的响应
     */
    @GET("api/feedbacks/order-no")
    suspend fun getFeedbacksByOrderNo(
        @Query("orderNo") orderNo: String
    ): Response<ApiResponse<List<com.example.chargelinkapp.data.model.Feedback>>>
}