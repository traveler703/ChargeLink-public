import request from "@/utils/request";

export function getAllStorageRecords() {
  return request({
    url: "/api/battery-storage-records",
    method: "get",
  });
}

export function getStorageRecordById(recordId) {
  return request({
    url: `/api/battery-storage-records/${recordId}`,
    method: "get",
  });
}

export function getStorageRecordsByBatteryId(batteryId) {
  return request({
    url: `/api/batteries/${batteryId}/storage-records`,
    method: "get",
  });
}

export function getStorageRecordsBySlotId(slotId) {
  return request({
    url: `/api/slots/${slotId}/storage-records`,
    method: "get",
  });
}

export function getCurrentStorageRecordByBatteryId(batteryId) {
  return request({
    url: `/api/batteries/${batteryId}/storage-records/current`,
    method: "get",
  });
}

export function getCurrentStorageRecordBySlotId(slotId) {
  return request({
    url: `/api/slots/${slotId}/storage-records/current`,
    method: "get",
  });
}

export function getActiveStorageRecords() {
  return request({
    url: "/api/battery-storage-records/active",
    method: "get",
  });
}

export function getStorageRecordsByCabinetId(cabinetId) {
  return request({
    url: `/api/battery-swap-cabinets/${cabinetId}/storage-records`,
    method: "get",
  });
}

export function getStorageRecordsByTimeRange(startTime, endTime) {
  return request({
    url: "/api/battery-storage-records/time-range",
    method: "get",
    params: {
      startTime,
      endTime,
    },
  });
}

export function getStorageRecordsWithDuration(minDuration, maxDuration) {
  return request({
    url: "/api/battery-storage-records/duration",
    method: "get",
    params: {
      minDuration,
      maxDuration,
    },
  });
}

export function countActiveStorageRecordsByBatteryId(batteryId) {
  return request({
    url: `/api/batteries/${batteryId}/storage-records/active-count`,
    method: "get",
  });
}

export function addStorageRecord(data) {
  return request({
    url: "/api/battery-storage-records",
    method: "post",
    data,
  });
}

export function storeBattery(slotId, batteryId) {
  return request({
    url: "/api/battery-storage-records/store",
    method: "post",
    params: {
      slotId,
      batteryId,
    },
  });
}

export function removeBattery(slotId, batteryId) {
  return request({
    url: "/api/battery-storage-records/remove",
    method: "post",
    params: {
      slotId,
      batteryId,
    },
  });
}

export function transferBattery(fromSlotId, toSlotId, batteryId) {
  return request({
    url: "/api/battery-storage-records/transfer",
    method: "post",
    params: {
      fromSlotId,
      toSlotId,
      batteryId,
    },
  });
}

export function completeStorageRecord(recordId, removedTime) {
  return request({
    url: `/api/battery-storage-records/${recordId}/complete`,
    method: "put",
    params: {
      removedTime,
    },
  });
}

export function updateStorageRecord(recordId, data) {
  return request({
    url: `/api/battery-storage-records/${recordId}`,
    method: "put",
    data,
  });
}

export function deleteStorageRecord(recordId) {
  return request({
    url: `/api/battery-storage-records/${recordId}`,
    method: "delete",
  });
}

export function deleteStorageRecordsByBatteryId(batteryId) {
  return request({
    url: `/api/batteries/${batteryId}/storage-records`,
    method: "delete",
  });
}

export function deleteStorageRecordsBySlotId(slotId) {
  return request({
    url: `/api/slots/${slotId}/storage-records`,
    method: "delete",
  });
}

export function getStorageRecordsByPage(params) {
  return request({
    url: "/api/battery-storage-records/page",
    method: "get",
    params,
  });
}