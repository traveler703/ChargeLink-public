/**
 * @author https://vuejs-core.cn
 * @description Mock已被禁用，此文件保留仅用于避免构建错误
 */

// 导入空的mock数组，避免报错
const mocks = []

export function mockXHR() {
  // Mock已被禁用，使用真实后端API
  console.warn('[Mock] Mock功能已被禁用，前端应用将使用真实后端API')
  return false
}

// 导出mocks列表，便于调试
export const mockList = mocks