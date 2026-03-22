import request from "@/utils/request";

export function getAllBatteryTypes() {
    return request({
        url: "/api/battery-types",
        method: "get",
    });
}

export function getBatteryTypeById(id) {
    return request({
        url: `/api/battery-types/${id}`,
        method: "get",
    });
}

export function addBatteryType(data) {
    return request({
        url: "/api/battery-types",
        method: "post",
        data,
    });
}

export function deleteBatteryType(id) {
    return request({
        url: `/api/battery-types/${id}`,
        method: "delete",
    });
}

