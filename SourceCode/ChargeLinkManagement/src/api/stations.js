import request from "@/utils/request";

export function getChargingStations() {
  return request({
    url: "/api/charging-stations",
    method: "get",
  });
}

export function getChargingStationById(stationId) {
  return request({
    url: `/api/charging-stations/${stationId}`,
    method: "get",
  });
}

export function getChargingPiles() {
  return request({
    url: "/api/charging-piles",
    method: "get",
  });
}

export function getSwapCabinets() {
  return request({
    url: "/api/battery-swap-cabinets",
    method: "get",
  });
}

export function addChargingPile(data) {
  return request({
    url: "/api/charging-piles",
    method: "post",
    data,
  });
}

export function updateChargingPileStatus(deviceId, status) {
  return request({
    url: `/api/charging-piles/${deviceId}/status`,
    method: "put",
    params: { status },
  });
}

export function deleteChargingPile(deviceId) {
  return request({
    url: `/api/charging-piles/${deviceId}`,
    method: "delete",
  });
}

export function addSwapCabinet(data) {
  return request({
    url: "/api/battery-swap-cabinets",
    method: "post",
    data,
  });
}

export function updateSwapCabinetStatus(deviceId, status) {
  return request({
    url: `/api/battery-swap-cabinets/${deviceId}/status`,
    method: "put",
    params: { status },
  });
}

export function deleteSwapCabinet(deviceId) {
  return request({
    url: `/api/battery-swap-cabinets/${deviceId}`,
    method: "delete",
  });
}

export function getCabinetSlots(cabinetId) {
  return request({
    url: `/api/battery-swap-cabinets/${cabinetId}/slots`,
    method: "get",
  });
}

export function getCurrentSlotStorageRecord(slotId) {
  return request({
    url: `/api/slots/${slotId}/storage-records/current`,
    method: "get",
  });
}

export function getBatteryIdBySlotId(slotId) {
  return request({
    url: `/api/slots/${slotId}/battery-id`,
    method: "get",
  });
}

export function updateStationStatus(stationId, status) {
  return request({
    url: `/api/charging-stations/${stationId}/status`,
    method: "put",
    params: { status },
  });
}

export function addStation(data) {
  return request({
    url: "/api/charging-stations",
    method: "post",
    data,
  });
}

export function deleteStation(stationId) {
  return request({
    url: `/api/charging-stations/${stationId}`,
    method: "delete",
  });
}

export function addSlot(data) {
  return request({
    url: "/api/slots",
    method: "post",
    data,
  });
}

export function deleteCabinetSlots(cabinetId) {
  return request({
    url: `/api/battery-swap-cabinets/${cabinetId}/slots`,
    method: "delete",
  });
}

export function getNearbyStations(latitude, longitude, radius) {
  return request({
    url: "/api/charging-stations/nearby",
    method: "get",
    params: {
      latitude,
      longitude,
      radius,
    },
  });
}

export function getChargingStationsByPage(currentPage, pageSize, stationType, status) {
  return request({
    url: "/api/charging-stations/page",
    method: "get",
    params: {
      currentPage,
      pageSize,
      stationType,
      status,
    },
  });
}

export function getBatterySwapCabinetsByPage(currentPage, pageSize, stationId, status) {
  return request({
    url: "/api/battery-swap-cabinets/page",
    method: "get",
    params: {
      currentPage,
      pageSize,
      stationId,
      status,
    },
  });
}

export function getChargingPilesByPage(currentPage, pageSize, stationId, status) {
  return request({
    url: "/api/charging-piles/page",
    method: "get",
    params: {
      currentPage,
      pageSize,
      stationId,
      status,
    },
  });
}

export function searchChargingStations(keyword) {
  return request({
    url: "/api/charging-stations/search",
    method: "get",
    params: {
      keyword,
    },
  });
}

/**
 * 搜索充电站（用于下拉框选择）
 * @param {string} keyword 搜索关键词（站点名称或地址），可为空
 * @param {number} limit 限制返回数量，默认10
 * @returns {Promise}
 */
export function searchChargingStationsForSelect(keyword = "", limit = 10) {
  return request({
    url: "/api/charging-stations/search/select",
    method: "get",
    params: {
      keyword,
      limit,
    },
  });
}

/**
 * 搜索充电站用于下拉框选择（限制10条）
 * @param {String} keyword 搜索关键词（可选，站点名称）
 * @returns {Promise} 返回匹配的充电站列表（最多10条）
 */
export function searchStationsForSelect(keyword) {
  return request({
    url: "/api/charging-stations/search-for-select",
    method: "get",
    params: {
      keyword: keyword || "",
    },
  });
}