package com.chargelink.worker.data.api

import com.chargelink.worker.data.model.ApiResponse
import com.chargelink.worker.data.models.OperationStaff
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 维修人员相关后端 API
 */
interface OperationStaffApiService {

    @POST("api/operation-staff/login")
    suspend fun login(
        @Query("phoneNumber") phoneNumber: String,
        @Query("password") password: String
    ): Response<ApiResponse<String>>

    @GET("api/operation-staff/{staffId}")
    suspend fun getStaffById(
        @Path("staffId") staffId: Long
    ): Response<ApiResponse<OperationStaff>>

    @GET("api/operation-staff/phone/{phoneNumber}")
    suspend fun getStaffByPhone(
        @Path("phoneNumber") phoneNumber: String
    ): Response<ApiResponse<OperationStaff>>

    @PUT("api/operation-staff/{staffId}/password")
    suspend fun updatePassword(
        @Path("staffId") staffId: Long,
        @Query("password") password: String
    ): Response<ApiResponse<String>>

    /**
     * 上传运维人员实时位置
     */
    @PUT("api/operation-staff/{staffId}/location")
    suspend fun updateLocation(
        @Path("staffId") staffId: Long,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double
    ): Response<ApiResponse<String>>

}

