import request from "@/utils/request";

export function getAllDeploymentRecords() {
    return request({
        url: "/api/battery-deployment-records",
        method: "get",
    });
}

export function getDeploymentRecordById(recordId) {
    return request({
        url: `/api/battery-deployment-records/${recordId}`,
        method: "get",
    });
}

export function getDeploymentRecordsByBatteryId(batteryId) {
    return request({
        url: `/api/batteries/${batteryId}/deployment-records`,
        method: "get",
    });
}

export function getLatestDeploymentRecordByBatteryId(batteryId) {
    return request({
        url: `/api/batteries/${batteryId}/deployment-records/latest`,
        method: "get",
    });
}

export function getDeploymentRecordsByEventType(eventType) {
    return request({
        url: `/api/battery-deployment-records/event-type/${eventType}`,
        method: "get",
    });
}

export function getDeploymentRecordsByOperator(operatorType, operatorId) {
    return request({
        url: "/api/battery-deployment-records/operator",
        method: "get",
        params: {
            operatorType,
            operatorId,
        },
    });
}

export function getDeploymentRecordsByTimeRange(startTime, endTime) {
    return request({
        url: "/api/battery-deployment-records/time-range",
        method: "get",
        params: {
            startTime,
            endTime,
        },
    });
}

export function getDeploymentRecordsByStatusChange(fromStatus, toStatus) {
    return request({
        url: "/api/battery-deployment-records/status-change",
        method: "get",
        params: {
            fromStatus,
            toStatus,
        },
    });
}

export function countDeploymentRecordsByBatteryId(batteryId) {
    return request({
        url: `/api/batteries/${batteryId}/deployment-records/count`,
        method: "get",
    });
}

export function addDeploymentRecord(data) {
    return request({
        url: "/api/battery-deployment-records",
        method: "post",
        data,
    });
}

export function recordBatteryDeployment(batteryId, eventType, fromStatus, toStatus, operatorType, operatorId, notes) {
    return request({
        url: "/api/battery-deployment-records/quick-record",
        method: "post",
        params: {
            batteryId,
            eventType,
            fromStatus,
            toStatus,
            operatorType,
            operatorId,
            notes,
        },
    });
}

export function updateDeploymentRecord(recordId, data) {
    return request({
        url: `/api/battery-deployment-records/${recordId}`,
        method: "put",
        data,
    });
}

export function deleteDeploymentRecord(recordId) {
    return request({
        url: `/api/battery-deployment-records/${recordId}`,
        method: "delete",
    });
}

export function deleteDeploymentRecordsByBatteryId(batteryId) {
    return request({
        url: `/api/batteries/${batteryId}/deployment-records`,
        method: "delete",
    });
}

// 分页查询
export function getDeploymentRecordsByPage(params) {
    return request({
        url: "/api/battery-deployment-records/page",
        method: "get",
        params,
    });
}