import request from "@/utils/request";
import { tokenName } from "@/config";

export async function login(data) {
  return request({
    url: "/api/regional-managers/login",
    method: "post",
    data,
  });
}

export function getUserInfo(accessToken) {
  return request({
    url: "/api/regional-managers/userInfo",
    method: "post",
    data: {
      [tokenName]: accessToken,
    },
  });
}

export function logout() {
  return request({
    url: "/api/regional-managers/logout",
    method: "post",
  });
}

export function register() {
  return request({
    url: "/api/regional-managers/register",
    method: "post",
  });
}

export function getOperationStaffByPhoneNumber(phoneNumber) {
  return request({
    url: `/api/regional-managers/phone/${phoneNumber}`,
    method: "get",
  });
}

export function getUserList(params) {
  return request({
    url: "/api/users",
    method: "get",
    params,
  });
}

// 根据ID获取用户
export function getUserById(userId) {
  return request({
    url: `/api/users/${userId}`,
    method: "get",
  });
}

// 根据手机号获取用户
export function getUserByPhone(phone) {
  return request({
    url: `/api/users/phone/${phone}`,
    method: "get",
  });
}

// 根据会员等级获取用户列表
export function getUserListByLevel(level, params) {
  return request({
    url: `/api/users/membership-level/${level}`,
    method: "get",
    params,
  });
}

export function getRechargeOrderList(params) {
  return request({
    url: "/api/recharge-orders",
    method: "get",
    params,
  });
}

// 根据订单ID获取充电订单
export function getRechargeOrderById(orderId) {
  return request({
    url: `/api/recharge-orders/${orderId}`,
    method: "get",
  });
}

// 获取特定用户的充电订单
export function getUserRechargeOrders(userId) {
  return request({
    url: `/api/recharge-orders/user/${userId}`,
    method: "get",
  });
}

// 根据状态获取充电订单列表
export function getRechargeOrdersByStatus(status, params) {
  return request({
    url: `/api/recharge-orders/status/${status}`,
    method: "get",
    params,
  });
}

// 获取换电订单列表
export function getSwapOrderList(params) {
  return request({
    url: "/api/swap-orders",
    method: "get",
    params,
  });
}

// 根据订单ID获取换电订单
export function getSwapOrderById(orderId) {
  return request({
    url: `/api/swap-orders/${orderId}`,
    method: "get",
  });
}

// 获取特定用户的换电订单
export function getUserSwapOrders(userId) {
  return request({
    url: `/api/swap-orders/user/${userId}`,
    method: "get",
  });
}

// 根据状态获取换电订单列表
export function getSwapOrdersByStatus(status, params) {
  return request({
    url: `/api/swap-orders/status/${status}`,
    method: "get",
    params,
  });
}

// 更新用户邮箱
export function updateUserEmail(userId, email) {
  return request({
    url: `/api/users/${userId}/email`,
    method: "put",
    params: { email },
  });
}

// 更新用户昵称
export function updateUserNickname(userId, nickname) {
  return request({
    url: `/api/users/${userId}/nickname`,
    method: "put",
    params: { nickname },
  });
}

// 更新用户联系电话
export function updateUserPhoneNumber(userId, phoneNumber) {
  return request({
    url: `/api/users/${userId}/phone-number`,
    method: "put",
    params: { phoneNumber },
  });
}
