package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "申请实体类，对应数据库中的 Application 表")
public class Application {
    
    @Schema(description = "申请ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long applicationId;

    @Schema(description = "运维人员ID", example = "1")
    private Long staffId;

    @Schema(description = "关联工单ID", example = "1")
    private Long workOrderId;

    @Schema(description = "是否关联工单", example = "true")
    private Boolean isRelatedWorkOrder;

    @Schema(description = "申请描述", example = "需要更换电池模块")
    private String description;

    @Schema(description = "申请状态", example = "pending")
    private String status;

    @Schema(description = "申请时间")
    private LocalDateTime applicationTime;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    // Constructors
    public Application() {
    }

    public Application(Long applicationId, Long staffId, Long workOrderId, Boolean isRelatedWorkOrder, 
                      String description, String status, LocalDateTime applicationTime, LocalDateTime createdTime) {
        this.applicationId = applicationId;
        this.staffId = staffId;
        this.workOrderId = workOrderId;
        this.isRelatedWorkOrder = isRelatedWorkOrder;
        this.description = description;
        this.status = status;
        this.applicationTime = applicationTime;
        this.createdTime = createdTime;
    }

    // Getters and Setters
    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public Long getWorkOrderId() {
        return workOrderId;
    }

    public void setWorkOrderId(Long workOrderId) {
        this.workOrderId = workOrderId;
    }

    public Boolean getIsRelatedWorkOrder() {
        return isRelatedWorkOrder;
    }

    public void setIsRelatedWorkOrder(Boolean isRelatedWorkOrder) {
        this.isRelatedWorkOrder = isRelatedWorkOrder;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getApplicationTime() {
        return applicationTime;
    }

    public void setApplicationTime(LocalDateTime applicationTime) {
        this.applicationTime = applicationTime;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }
}
