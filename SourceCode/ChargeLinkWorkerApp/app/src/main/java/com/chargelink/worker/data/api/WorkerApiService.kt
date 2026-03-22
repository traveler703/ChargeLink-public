package com.chargelink.worker.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 运维端相关后端接口
 * 路径严格参考后端 OperationStaffController / WorkOrderController / ChargingStationController
 */
interface WorkerApiService {

    /**
     * 运维人员登录
     * POST /api/operation-staff/login
     */
    @FormUrlEncoded
    @POST("/api/operation-staff/login")
    suspend fun loginOperationStaff(
        @Field("phoneNumber") phoneNumber: String,
        @Field("password") password: String
    ): Response<ApiResponse<String>>

    /**
     * 获取全部运维人员（用于按手机号找到当前登录运维信息）
     * GET /api/operation-staff
     */
    @GET("/api/operation-staff")
    suspend fun getAllOperationStaff(): Response<ApiResponse<List<OperationStaffDto>>>

    /**
     * 获取工单列表，可按状态过滤
     * GET /api/work-orders?status=xxx
     */
    @GET("/api/work-orders")
    suspend fun getWorkOrders(
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<WorkOrderDto>>>

    /**
     * 根据维修人员的ID获取其所有工单
     * GET /api/work-orders/staff/{staffId}
     */
    @GET("/api/work-orders/staff/{staffId}")
    suspend fun getWorkOrdersByStaffId(
        @Path("staffId") staffId: Long
    ): Response<ApiResponse<List<WorkOrderDto>>>

    /**
     * 根据站点编号获取其详细信息
     * GET /api/charging-stations/{stationId}
     */
    @GET("/api/charging-stations/{stationId}")
    suspend fun getChargingStationById(
        @Path("stationId") stationId: Long
    ): Response<ApiResponse<ChargingStationDto>>

    /**
     * 根据充电桩ID获取其详细信息
     * GET /api/charging-piles/{deviceId}
     */
    @GET("/api/charging-piles/{deviceId}")
    suspend fun getChargingPileById(
        @Path("deviceId") deviceId: Long
    ): Response<ApiResponse<ChargingPileDto>>

    /**
     * 根据换电柜ID获取其详细信息
     * GET /api/battery-swap-cabinets/{deviceId}
     */
    @GET("/api/battery-swap-cabinets/{deviceId}")
    suspend fun getBatterySwapCabinetById(
        @Path("deviceId") deviceId: Long
    ): Response<ApiResponse<BatterySwapCabinetDto>>

    /**
     * 根据电池ID获取当前存放记录
     * GET /api/batteries/{batteryId}/storage-records/current
     */
    @GET("/api/batteries/{batteryId}/storage-records/current")
    suspend fun getBatteryStorageRecord(
        @Path("batteryId") batteryId: Long
    ): Response<ApiResponse<BatteryStorageRecordDto>>

    /**
     * 根据槽位ID获取其详细信息
     * GET /api/slots/{slotId}
     */
    @GET("/api/slots/{slotId}")
    suspend fun getSlotById(
        @Path("slotId") slotId: Long
    ): Response<ApiResponse<SlotDto>>

    /**
     * 完成工单
     * PUT /api/work-orders/{id}/complete?resolutionDetails=xxx
     */
    @PUT("/api/work-orders/{id}/complete")
    suspend fun completeWorkOrder(
        @Path("id") workOrderId: Long,
        @Query("resolutionDetails") resolutionDetails: String
    ): Response<ApiResponse<String>>

    /**
     * 更新维修人员密码
     * PUT /api/operation-staff/{staffId}/password?password=xxx
     */
    @PUT("/api/operation-staff/{staffId}/password")
    suspend fun updatePassword(
        @Path("staffId") staffId: Long,
        @Query("password") password: String
    ): Response<ApiResponse<String>>

    /**
     * 获取全部充电站
     * GET /api/charging-stations
     */
    @GET("/api/charging-stations")
    suspend fun getChargingStations(): Response<ApiResponse<List<ChargingStationDto>>>

    /**
     * 查询附近充电站
     * GET /api/charging-stations/nearby
     */
    @GET("/api/charging-stations/nearby")
    suspend fun getNearbyStations(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius") radius: Double = 5.0
    ): Response<ApiResponse<List<ChargingStationDto>>>

    /**
     * 根据订单编号查询反馈
     * GET /api/feedbacks/order-no?orderNo=xxx
     */
    @GET("/api/feedbacks/order-no")
    suspend fun getFeedbacksByOrderNo(
        @Query("orderNo") orderNo: String
    ): Response<ApiResponse<List<FeedbackDto>>>
}
