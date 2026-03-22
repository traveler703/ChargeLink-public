import request from '@/utils/request'

// 获取反馈列表（分页）
export function getFeedbacksByPage(params) {
  return request({
    url: '/api/feedbacks/page',
    method: 'get',
    params,
  })
}

// 获取反馈详情
export function getFeedbackDetail(id) {
  return request({
    url: `/api/feedbacks/${id}`,
    method: 'get',
  })
}

// 更新反馈状态
export function updateFeedbackStatus(id, data) {
  return request({
    url: `/api/feedbacks/${id}/status`,
    method: 'put',
    data,
  })
}

// 批量更新反馈状态
export function batchUpdateFeedbackStatus(ids, data) {
  return request({
    url: '/api/feedbacks/batch-status',
    method: 'put',
    data: {
      ids,
      ...data
    }
  })
}

// 删除反馈
export function deleteFeedback(id) {
  return request({
    url: `/api/feedbacks/${id}`,
    method: 'delete',
  })
}

// 批量删除反馈
export function batchDeleteFeedbacks(ids) {
  return request({
    url: '/api/feedbacks/batch',
    method: 'delete',
    data: { ids }
  })
}

// 获取反馈统计数据
export function getFeedbackStatistics(params) {
  return request({
    url: '/api/feedbacks/statistics',
    method: 'get',
    params,
  })
}

// 导出反馈数据
export function exportFeedbacks(params) {
  return request({
    url: '/api/feedbacks/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 根据订单编号查询反馈
export function getFeedbacksByOrderNo(orderNo) {
  return request({
    url: '/api/feedbacks/order-no',
    method: 'get',
    params: { orderNo }
  })
}
