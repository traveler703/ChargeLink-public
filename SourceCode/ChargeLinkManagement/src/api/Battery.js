// 兼容导出（历史原因：部分页面使用 "@/api/battery" 引用，但源文件为 "Battery.js"）
export * from "./Battery";

import request from "@/utils/request";

export function getAllBatteries() {
    return request({
        url: "/api/batteries",
        method: "get",
    });
}

export function getBatteryById(batteryId) {
    return request({
        url: `/api/batteries/${batteryId}`,
        method: "get",
    });
}

export function getBatteriesByStatus(status) {
    return request({
        url: `/api/batteries/status/${status}`,
        method: "get",
    });
}

export function getBatteriesByType(batteryType) {
    return request({
        url: `/api/batteries/type/${batteryType}`,
        method: "get",
    });
}

export function getBatteriesNeedMaintenance(healthThreshold) {
    return request({
        url: "/api/batteries/need-maintenance",
        method: "get",
        params: {
            healthThreshold,
        },
    });
}

export function countBatteriesByStatus(status) {
    return request({
        url: `/api/batteries/count/${status}`,
        method: "get",
    });
}

export function addBattery(data) {
    return request({
        url: "/api/batteries",
        method: "post",
        data,
    });
}

// 新增接口：电池出库入柜
export function stockoutBatteryToCabinet(data) {
    return request({
        url: "/api/batteries/stockout-to-cabinet",
        method: "post",
        data,
    });
}

// 新增接口：用户从槽位取出电池
export function takeBatteryFromSlot(userId, slotId) {
    return request({
        url: "/api/batteries/take-from-slot",
        method: "post",
        params: {
            userId,
            slotId,
        },
    });
}

// 新增接口：用户将电池放回槽位
export function returnBatteryToSlot(userId, slotId, batteryId) {
    return request({
        url: "/api/batteries/return-to-slot",
        method: "post",
        params: {
            userId,
            slotId,
            batteryId,
        },
    });
}

// 新增接口：支付换电订单
export function paySwapOrder(userId, orderId) {
    return request({
        url: "/api/batteries/pay-swap-order",
        method: "post",
        params: {
            userId,
            orderId,
        },
    });
}

export function updateBattery(batteryId, data) {
    return request({
        url: `/api/batteries/${batteryId}`,
        method: "put",
        data,
    });
}

export function updateBatteryStatus(batteryId, status) {
    return request({
        url: `/api/batteries/${batteryId}/status`,
        method: "put",
        params: {
            status,
        },
    });
}

export function updateBatteryHealth(batteryId, healthPercentage) {
    return request({
        url: `/api/batteries/${batteryId}/health`,
        method: "put",
        params: {
            healthPercentage,
        },
    });
}

export function incrementCycleCount(batteryId) {
    return request({
        url: `/api/batteries/${batteryId}/increment-cycle`,
        method: "put",
    });
}

export function updateLastMaintenanceDate(batteryId) {
    return request({
        url: `/api/batteries/${batteryId}/maintenance`,
        method: "put",
    });
}

export function retireBatteryIfUnhealthy(batteryId, retireThreshold) {
    return request({
        url: `/api/batteries/${batteryId}/check-retire`,
        method: "put",
        params: {
            retireThreshold,
        },
    });
}

export function deleteBattery(batteryId) {
    return request({
        url: `/api/batteries/${batteryId}`,
        method: "delete",
    });
}

// 分页查询
export function getBatteriesByPage(params) {
    return request({
        url: "/api/batteries/page",
        method: "get",
        params,
    });
}