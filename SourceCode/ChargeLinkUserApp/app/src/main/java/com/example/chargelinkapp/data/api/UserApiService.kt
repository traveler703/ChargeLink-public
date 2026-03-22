package com.example.chargelinkapp.data.api

import com.example.chargelinkapp.data.model.ApiResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import okhttp3.MultipartBody

import com.example.chargelinkapp.data.model.UserDto

/**
 * 用户相关后端 API
 */
interface UserApiService {

    @FormUrlEncoded
    @POST("api/users/login")
    suspend fun login(
        @Field("phoneNumber") phoneNumber: String,
        @Field("password") password: String
    ): Response<ApiResponse<Boolean>>

    @FormUrlEncoded
    @POST("api/users/register")
    suspend fun register(
        @Field("phoneNumber") phoneNumber: String,
        @Field("password") password: String,
        @Field("nickname") nickname: String?
    ): Response<ApiResponse<Boolean>>

    @FormUrlEncoded
    @POST("api/users/forgot-password")
    suspend fun forgotPassword(
        @Field("phoneNumber") phoneNumber: String,
        @Field("password") password: String
    ): Response<ApiResponse<String>>

    @GET("api/users/phone/{phoneNumber}")
    suspend fun getUserByPhone(
        @Path("phoneNumber") phoneNumber: String
    ): Response<ApiResponse<UserDto>>

    @GET("api/users/{userId}")
    suspend fun getUserById(
        @Path("userId") userId: Long
    ): Response<ApiResponse<UserDto>>

    @FormUrlEncoded
    @PUT("api/users/{userId}/nickname")
    suspend fun updateNickname(
        @Path("userId") userId: Long,
        @Field("nickname") nickname: String
    ): Response<ApiResponse<String>>

    @FormUrlEncoded
    @PUT("api/users/{userId}/email")
    suspend fun updateEmail(
        @Path("userId") userId: Long,
        @Field("email") email: String
    ): Response<ApiResponse<String>>

    @FormUrlEncoded
    @PUT("api/users/{userId}/avatar")
    suspend fun updateAvatar(
        @Path("userId") userId: Long,
        @Field("avatarUrl") avatarUrl: String
    ): Response<ApiResponse<String>>

    @FormUrlEncoded
    @PUT("api/users/{userId}/profile")
    suspend fun updateUserProfile(
        @Path("userId") userId: Long,
        @Field("nickname") nickname: String?,
        @Field("email") email: String?,
        @Field("avatarUrl") avatarUrl: String?
    ): Response<ApiResponse<String>>

    /**
     * 上传文件到服务器
     * @param folder 存储文件夹（例如 "avatars"）
     * @param file 要上传的文件
     * @return 上传后的文件信息，包含 url
     */
    @Multipart
    @POST("api/files/upload")
    suspend fun uploadFile(
        @Part("folder") folder: okhttp3.RequestBody,
        @Part file: MultipartBody.Part
    ): Response<ApiResponse<Map<String, String>>>

}
