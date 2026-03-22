package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

@Schema(description = "工单实体类")
public class WorkOrder {

    @Schema(description = "工单ID")
    @JsonProperty("workOrderId")
    private Long workOrderId;

    @Schema(description = "标题")
    @JsonProperty("title")
    private String title;

    @Schema(description = "描述")
    @JsonProperty("description")
    private String description;

    @Schema(description = "类型（repair / inspection / maintenance / other）")
    @JsonProperty("orderType")
    private String orderType;

    @Schema(description = "状态（pending / assigned / in_progress / completed / cancelled）")
    private String status;

    @Schema(description = "运维人员ID")
    private Long staffId;

    @Schema(description = "管理员ID")
    private Long adminId;

    @Schema(description = "处理结果详情")
    private String resolutionDetails;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "最后更新时间")
    private LocalDateTime lastUpdated;

    // ✅ 新增字段
    @Schema(description = "站点ID")
    @JsonProperty("stationId")
    private Long stationId;

    @Schema(description = "设备ID")
    @JsonProperty("deviceId")
    private Long deviceId;

    @Schema(description = "设备类型（charger / cabinet）")
    @JsonProperty("deviceType")
    private String deviceType;

    @Schema(description = "截止时间")
    @JsonProperty("deadline")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadline;

    // Constructors
    public WorkOrder() {
    }

    public WorkOrder(Long workOrderId, String title, String description, String orderType, String status, 
                    Long staffId, Long adminId, String resolutionDetails, LocalDateTime createdTime, LocalDateTime lastUpdated) {
        this.workOrderId = workOrderId;
        this.title = title;
        this.description = description;
        this.orderType = orderType;
        this.status = status;
        this.staffId = staffId;
        this.adminId = adminId;
        this.resolutionDetails = resolutionDetails;
        this.createdTime = createdTime;
        this.lastUpdated = lastUpdated;
    }

    // Getters and Setters
    public Long getWorkOrderId() {
        return workOrderId;
    }

    public void setWorkOrderId(Long workOrderId) {
        this.workOrderId = workOrderId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getResolutionDetails() {
        return resolutionDetails;
    }

    public void setResolutionDetails(String resolutionDetails) {
        this.resolutionDetails = resolutionDetails;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    // 新增字段 Getter/Setter
    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    @Override
    public String toString() {
        return "WorkOrder{" +
                "workOrderId=" + workOrderId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", orderType='" + orderType + '\'' +
                ", status='" + status + '\'' +
                ", staffId=" + staffId +
                ", adminId=" + adminId +
                ", resolutionDetails='" + resolutionDetails + '\'' +
                ", createdTime=" + createdTime +
                ", lastUpdated=" + lastUpdated +
                ", stationId=" + stationId +
                ", deviceId=" + deviceId +
                ", deviceType='" + deviceType + '\'' +
                ", deadline=" + deadline +
                '}';
    }
}
