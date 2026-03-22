import request from "@/utils/request";

// ========== 充电套餐相关接口 ==========

/**
 * 分页查询充电套餐列表
 * @param {Object} params - 查询参数
 * @param {String} params.planName - 套餐名称（关键词搜索，支持模糊匹配）
 * @param {String} params.status - 状态筛选：ACTIVE(启用) 或 INACTIVE(禁用)
 * @param {Number} params.pageNum - 页码，从1开始
 * @param {Number} params.pageSize - 每页大小，最大100
 * @returns {Promise}
 */
export function getChargePlanList(params = {}) {
  return request({
    url: "/api/charge-plans",
    method: "get",
    params: {
      planName: params.planName,
      status: params.status,
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10,
    },
  });
}

/**
 * 获取充电套餐详情
 * @param {Number} planId - 套餐ID
 * @returns {Promise}
 */
export function getChargePlanDetail(planId) {
  return request({
    url: `/api/charge-plans/${planId}`,
    method: "get",
  });
}

/**
 * 创建充电套餐
 * @param {Object} data - 套餐数据
 * @param {Number} data.adminId - 管理员ID
 * @param {String} data.planName - 套餐名称
 * @param {String} data.description - 套餐描述
 * @param {Number} data.durationDays - 有效期天数（必须大于0）
 * @param {Number} data.price - 套餐价格（必须大于等于0）
 * @param {String} data.status - 套餐状态：ACTIVE(启用) 或 INACTIVE(禁用)，默认为 ACTIVE
 * @returns {Promise}
 */
export function createChargePlan(data) {
  return request({
    url: "/api/charge-plans/duration",
    method: "post",
    data: {
      adminId: data.adminId,
      planName: data.planName,
      description: data.description || "",
      durationDays: data.durationDays,
      price: data.price,
      status: data.status || "ACTIVE",
    },
  });
}

/**
 * 更新充电套餐
 * @param {Number} planId - 套餐ID
 * @param {Object} data - 套餐数据
 * @param {String} data.planName - 套餐名称
 * @param {String} data.description - 套餐描述
 * @param {Number} data.price - 套餐价格（必须大于等于0）
 * @param {Number} data.durationDays - 有效期天数（必须大于0）
 * @param {String} data.status - 套餐状态：ACTIVE(启用) 或 INACTIVE(禁用)
 * @returns {Promise}
 */
export function updateChargePlan(planId, data) {
  return request({
    url: `/api/charge-plans/${planId}`,
    method: "put",
    data: {
      planName: data.planName,
      description: data.description || "",
      price: data.price,
      durationDays: data.durationDays,
      status: data.status,
    },
  });
}

/**
 * 删除充电套餐
 * @param {Number} planId - 套餐ID
 * @returns {Promise}
 */
export function deleteChargePlan(planId) {
  return request({
    url: `/api/charge-plans/${planId}`,
    method: "delete",
  });
}

