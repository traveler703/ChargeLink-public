import request from "@/utils/request";

// ========== 充电策略相关接口 ==========

// 获取充电策略列表
export function getChargingPolicyList(params) {
  return request({
    url: "/api/pricing-policies/charging",
    method: "get",
    params,
  });
}

// 根据ID获取充电策略
export function getChargingPolicyById(policyId) {
  return request({
    url: `/api/pricing-policies/charging/${policyId}`,
    method: "get",
  });
}

// 根据状态获取充电策略列表
export function getChargingPoliciesByStatus(status, params) {
  return request({
    url: `/api/pricing-policies/charging/status/${status}`,
    method: "get",
    params,
  });
}

// 创建充电策略
export function createChargingPolicy(data) {
  return request({
    url: "/api/pricing-policies/charging",
    method: "post",
    data,
  });
}

// 更新充电策略
export function updateChargingPolicy(policyId, data) {
  return request({
    url: `/api/pricing-policies/charging/${policyId}`,
    method: "put",
    data,
  });
}

// 删除充电策略
export function deleteChargingPolicy(policyId) {
  return request({
    url: `/api/pricing-policies/charging/${policyId}`,
    method: "delete",
  });
}

// ========== 通用接口（兼容旧代码） ==========

// 获取定价策略列表（兼容旧代码，默认返回充电策略）
export function getPricingPolicyList(params) {
  return getChargingPolicyList(params);
}

// 根据ID获取定价策略（兼容旧代码）
export function getPricingPolicyById(policyId) {
  return getChargingPolicyById(policyId);
}

// 根据状态获取定价策略列表（兼容旧代码）
export function getPricingPoliciesByStatus(status, params) {
  return getChargingPoliciesByStatus(status, params);
}

// 创建定价策略（兼容旧代码）
export function createPricingPolicy(data) {
  return createChargingPolicy(data);
}

// 更新定价策略（兼容旧代码）
export function updatePricingPolicy(policyId, data) {
  return updateChargingPolicy(policyId, data);
}

// 删除定价策略（兼容旧代码）
export function deletePricingPolicy(policyId) {
  return deleteChargingPolicy(policyId);
}

// ========== 价格策略相关接口（新API） ==========

// 根据资源类型获取价格策略列表
export function getPriceStrategiesByResource(resourceType) {
  return request({
    url: `/api/price-strategies/resource/${resourceType}`,
    method: "get",
  });
}

// 创建价格策略
export function createPriceStrategy(data) {
  return request({
    url: "/api/price-strategies",
    method: "post",
    data,
  });
}

// 根据条件筛选价格策略
export function getPriceStrategiesByFilters(params) {
  return request({
    url: "/api/price-strategies/filter",
    method: "get",
    params,
  });
}

// 停止价格策略（设置状态为inactive并记录失效时间）
export function stopPriceStrategy(policyId) {
  return request({
    url: `/api/price-strategies/${policyId}/stop`,
    method: "put",
  });
}

