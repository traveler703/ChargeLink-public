/**
 * @author https://github.com/zxwk1998/vue-admin-better （不想保留author可删除）
 * @description 登录、获取用户信息、退出登录、清除accessToken逻辑，不建议修改
 */

// 导入API接口函数
import { getUserInfo, login, logout, getOperationStaffByPhoneNumber } from "@/api/user";
// 导入token工具函数
import {
  getAccessToken,
  removeAccessToken,
  setAccessToken,
} from "@/utils/accessToken";
// 导入路由重置函数
import { resetRouter } from "@/router";
// 导入配置信息
import { title, tokenName } from "@/config";
// 导入Element Plus消息组件
import { ElMessage } from "element-plus";

// 定义状态管理
const state = () => ({
  accessToken: getAccessToken(), // 访问令牌，从本地存储初始化
  username: "", // 用户名
  avatar: "", // 用户头像
  email: "", // 用户邮箱
  permissions: [], // 用户权限列表
  operationStaff: JSON.parse(localStorage.getItem("operationStaff") || "null"), // 运维人员信息（含adminId）
});

// 定义getters，用于获取状态
const getters = {
  accessToken: (state) => state.accessToken,
  username: (state) => state.username,
  avatar: (state) => state.avatar,
  email: (state) => state.email,
  permissions: (state) => state.permissions,
  operationStaff: (state) => state.operationStaff,
  adminId: (state) => state.operationStaff?.adminId || null,
};

// 定义mutations，用于同步修改状态
const mutations = {
  /**
   * 设置访问令牌
   * @param {Object} state - 状态对象
   * @param {string} accessToken - 访问令牌
   */
  setAccessToken(state, accessToken) {
    state.accessToken = accessToken;
    setAccessToken(accessToken); // 同时保存到本地存储
  },
  
  /**
   * 设置用户名
   * @param {Object} state - 状态对象
   * @param {string} username - 用户名
   */
  setUsername(state, username) {
    state.username = username;
  },
  
  /**
   * 设置用户头像
   * @param {Object} state - 状态对象
   * @param {string} avatar - 头像URL
   */
  setAvatar(state, avatar) {
    state.avatar = avatar;
  },
    /**
   * 设置用户邮箱 ← 新增mutation
   * @param {Object} state - 状态对象
   * @param {string} email - 用户邮箱
   */
  setEmail(state, email) {
    state.email = email;
  },
  
  /**
   * 设置用户权限
   * @param {Object} state - 状态对象
   * @param {Array} permissions - 权限数组
   */
  setPermissions(state, permissions) {
    state.permissions = permissions;
  },
  /**
   * 设置运维人员信息（管理员）
   */
  setOperationStaff(state, staff) {
    state.operationStaff = staff || null;
    if (staff) {
      localStorage.setItem("operationStaff", JSON.stringify(staff));
    } else {
      localStorage.removeItem("operationStaff");
    }
  },
};

// 定义actions，用于处理异步操作
const actions = {
  /**
   * 设置权限的action
   * @param {Object} context - 上下文对象
   * @param {Array} permissions - 权限数组
   */
  setPermissions({ commit }, permissions) {
    commit("setPermissions", permissions);
  },
  
  /**
   * 用户登录
   * @param {Object} context - 上下文对象
   * @param {Object} userInfo - 用户登录信息（用户名、密码等）
   */
  async login({ commit }, userInfo) {
    // 调用登录API
    const { data } = await login(userInfo);  // ← 这里触发API
    // 从响应数据中获取token
    const accessToken = data[tokenName];
    
    if (accessToken) {
      // 登录成功，设置token
      commit("setAccessToken", accessToken);
      // 额外：根据手机号拉取运维人员信息并缓存
      try {
        if (userInfo && userInfo.phoneNumber) {
          const res = await getOperationStaffByPhoneNumber(userInfo.phoneNumber);
          // 期望返回结构 { code, msg, data }
          const staff = res?.data;
          if (staff && staff.adminId) {
            commit("setOperationStaff", staff);
          } else {
            // 若后端套了一层 {code, msg, data}，此处已取 data；若不是，则兜底尝试 res.data.data
            const nested = res && res.data && res.data.data;
            if (nested && nested.adminId) commit("setOperationStaff", nested);
          }
        }
      } catch (e) {
        console.warn("获取运维人员信息失败", e);
      }
      
      // 根据当前时间生成问候语
      const hour = new Date().getHours();
      const thisTime =
        hour < 8
          ? "早上好"
          : hour <= 11
          ? "上午好"
          : hour <= 13
          ? "中午好"
          : hour < 18
          ? "下午好"
          : "晚上好";
      
      // 显示欢迎消息
      ElMessage.success(`欢迎登录${title}，${thisTime}！`);
    } else {
      // 登录失败，显示错误信息
      ElMessage.error(`登录接口异常，未正确返回${tokenName}...`);
    }
  },
  

  /**
   * 获取用户信息
   * @param {Object} context - 上下文对象
   * @returns {Array|boolean} 返回权限数组或false
   */
  async getUserInfo({ commit, state }) {
    try {
      // 调用获取用户信息API，传递当前token
      const { data } = await getUserInfo(state.accessToken);
      
      if (!data) {
        // 数据为空，验证失败
        ElMessage.error("验证失败，请重新登录...");
        return false;
      }
      
      // 从响应数据中解构用户信息
      let { permissions, username, avatar,email } = data;
      
      // 验证用户信息完整性
      if (permissions && username && Array.isArray(permissions)) {
        // 提交用户信息到状态管理
        commit("setPermissions", permissions);
        commit("setUsername", username);
        commit("setAvatar", avatar);
        commit("setEmail", email || ""); 
        console.log("照片：", avatar);
        return permissions; // 返回权限数组
      } else {
        // 用户信息不完整或格式错误
        ElMessage.error("用户信息接口异常");
        return false;
      }
    } catch (error) {
      // 捕获并处理错误
      console.error("获取用户信息失败:", error);
      ElMessage.error("获取用户信息失败，请重新登录");
      return false;
    }
  },
  
  /**
   * 用户退出登录
   * @param {Object} context - 上下文对象
   */
  async logout({ dispatch }) {
    // 调用退出登录API
    await logout(state.accessToken);
    // 重置访问令牌
    await dispatch("resetAccessToken");
    // 重置路由
    await resetRouter();
    // 刷新页面，完成退出流程
    location.reload();
  },
  
  /**
   * 重置访问令牌和相关状态
   * @param {Object} context - 上下文对象
   */
  resetAccessToken({ commit }) {
    // 清空权限列表
    commit("setPermissions", []);
    // 清空访问令牌
    commit("setAccessToken", "");
    // 从本地存储移除令牌
    removeAccessToken();
    // 清理运维人员缓存
    commit("setOperationStaff", null);
  },
};

// 导出Vuex模块
export default { state, getters, mutations, actions };