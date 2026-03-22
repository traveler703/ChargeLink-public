/**
 * @description 导出默认网路配置 - 已移除Mock，使用真实后端API
 **/
// 根据环境变量决定 baseURL
// 开发环境：使用空字符串，API路径本身已包含 /api 前缀，通过 devServer 代理转发
// 生产环境：使用完整的服务器地址
const isDevelopment = process.env.NODE_ENV === 'development';
const network = {
  // 后端API接口地址
  // 开发环境使用空字符串（API路径已包含/api前缀），生产环境使用完整URL
  baseURL: isDevelopment ? '' : 'http://120.55.5.73:8080',
  //配后端数据的接收方式application/json或者application/x-www-form-urlencoded;charset=UTF-8
  // 使用标准的 application/json，避免代理传递时出现问题
  contentType: "application/json",
  //消息框消失时间
  messageDuration: 3000,
  //最长请求时间
  requestTimeout: 15000,
  //操作正常code，支持String、Array、int多种类型
  successCode: [200, 0],
  //登录失效code
  invalidCode: 402,
  //无权限code
  noPermissionCode: 401,
};
module.exports = network;