/**
 * 数据统计分析 API
 */
import request from "@/utils/request";

/**
 * 获取站点收入排行榜
 * @param {number} topN - 排行数量，默认10
 * @param {string} orderType - 订单类型: recharge/swap/all
 */
export function getStationRevenueTop(topN = 10, orderType = 'all') {
  return request({
    url: "/api/statistics/station-revenue-top",
    method: "get",
    params: { topN, orderType }
  });
}

/**
 * 获取订单量趋势
 * @param {Object} params - 查询参数
 * @param {number} params.stationId - 站点ID（可选）
 * @param {string} params.startDate - 开始日期 (yyyy-MM-dd)
 * @param {string} params.endDate - 结束日期 (yyyy-MM-dd)
 * @param {string} params.orderType - 订单类型: recharge/swap/all
 */
export function getOrderTrend(params = {}) {
  return request({
    url: "/api/statistics/order-trend",
    method: "get",
    params: { orderType: 'all', ...params }
  });
}

/**
 * 获取站点利用率（热力图数据）
 * @param {string} orderType - 订单类型: recharge/swap/all
 */
export function getStationUtilization(orderType = 'all') {
  return request({
    url: "/api/statistics/station-utilization",
    method: "get",
    params: { orderType }
  });
}

/**
 * 获取高峰时段分析
 * @param {number} stationId - 站点ID（可选）
 * @param {string} orderType - 订单类型: recharge/swap/all
 */
export function getPeakHourAnalysis(stationId = null, orderType = 'all') {
  const params = { orderType };
  if (stationId) params.stationId = stationId;
  return request({
    url: "/api/statistics/peak-hours",
    method: "get",
    params
  });
}
