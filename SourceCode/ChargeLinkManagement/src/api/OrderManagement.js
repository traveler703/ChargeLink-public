import request from '@/utils/request'

// 获取全部工单或按状态过滤
export function listWorkOrders(status) {
  return request({
    url: '/api/work-orders',
    method: 'get',
    params: { status }
  })
}

// 获取单个工单详情
export function getWorkOrderById(id) {
  return request({
    url: `/api/work-orders/${id}`,
    method: 'get',
  })
}

// 创建工单
export function createWorkOrder(data) {
  return request({
    url: '/api/work-orders',
    method: 'post',
    data,
  })
}

// 更新工单
export function updateWorkOrder(id, data) {
  return request({
    url: `/api/work-orders/${id}`,
    method: 'put',
    data,
  })
}

// 分配工单
export function assignWorkOrder(id, staffId) {
  return request({
    url: `/api/work-orders/${id}/assign`,
    method: 'put',
    params: { staffId },
  })
}

// 完成工单
export function completeWorkOrder(id, resolutionDetails) {
  return request({
    url: `/api/work-orders/${id}/complete`,
    method: 'put',
    params: { resolutionDetails },
  })
}

// 删除工单
export function deleteWorkOrder(id) {
  return request({
    url: `/api/work-orders/${id}`,
    method: 'delete',
  })
}

// 导出工单数据
export function exportWorkOrders(params) {
  return request({
    url: '/api/work-orders/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
