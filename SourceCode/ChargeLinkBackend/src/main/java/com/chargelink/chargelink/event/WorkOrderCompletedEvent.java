package com.chargelink.chargelink.event;

import org.springframework.context.ApplicationEvent;

/**
 * 工单完成事件
 */
public class WorkOrderCompletedEvent extends ApplicationEvent {

    private final Long workOrderId;
    private final String title;
    private final String resolutionDetails;

    public WorkOrderCompletedEvent(Object source, Long workOrderId, String title, String resolutionDetails) {
        super(source);
        this.workOrderId = workOrderId;
        this.title = title;
        this.resolutionDetails = resolutionDetails;
    }

    public Long getWorkOrderId() {
        return workOrderId;
    }

    public String getTitle() {
        return title;
    }

    public String getResolutionDetails() {
        return resolutionDetails;
    }
}