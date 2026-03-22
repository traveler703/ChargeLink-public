import request from '@/utils/request'

export function getPersonnelByPage(params) {
  return request({
    url: '/api/operation-staff',
    method: 'get',
    params,
  })
}

export function addPerson(data) {
  return request({
    url: '/api/operation-staff',
    method: 'post',
    data,
  })
}

export function updatePerson(id, data) {
  return request({
    url: `/api/operation-staff/${id}`,
    method: 'put',
    data,
  })
}

export function deletePerson(id) {
  return request({
    url: `/api/operation-staff/${id}`,
    method: 'delete',
  })
}

// 批量导入运维人员
export function batchImportOperationStaff(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/api/operation-staff/batch-import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 导出运维人员数据
export function exportOperationStaff(params) {
  return request({
    url: '/api/operation-staff/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
