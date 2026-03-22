import axios from "axios";
import {
  baseURL,
  contentType,
  debounce,
  invalidCode,
  loginInterception,
  noPermissionCode,
  requestTimeout,
  successCode,
  tokenName,
} from "@/config";
import store from "@/store";
import qs from "qs";
import router from "@/router";
import { isArray } from "@/utils/validate";
import { ElLoading, ElMessage } from "element-plus";
import { pickBy, identity } from "lodash-es";

let loadingInstance;

/**
 * @author https://github.com/zxwk1998/vue-admin-better （不想保留author可删除）
 * @description 处理code异常
 * @param {*} code
 * @param {*} msg
 */
const handleCode = (code, msg) => {
  // 检查是否是业务逻辑错误（如已存在策略等）
  const isBusinessError = msg && (
    msg.includes("已存在") || 
    msg.includes("只能有一个") ||
    msg.includes("该省市已存在") ||
    msg.includes("该省市区已存在") ||
    msg.includes("业务逻辑错误") ||
    msg.includes("业务验证失败")
  );
  
  switch (code) {
    case invalidCode:
      ElMessage.error(msg || `后端接口${code}异常`);
      store.dispatch("user/resetAccessToken");
      if (loginInterception) {
        location.reload();
      }
      break;
    case noPermissionCode:
      router.push({ path: "/401" }).catch(() => {});
      break;
    default:
      // 业务逻辑错误已经在响应拦截器中处理了，这里不应该再显示
      // 如果handleCode被调用，说明响应拦截器没有识别到业务逻辑错误
      // 但为了安全起见，这里也不显示业务逻辑错误（避免重复显示）
      if (!isBusinessError) {
        ElMessage.error(msg || `后端接口${code}异常`);
      }
      break;
  }
};

// 请求重试配置
const retryConfig = {
  retry: 3, // 重试次数
  retryDelay: 1000, // 重试间隔时间
};

// 创建axios实例
const instance = axios.create({
  baseURL,
  timeout: requestTimeout,
  headers: {
    "Content-Type": contentType,
  },
});

// 请求重试方法
instance.defaults.retry = retryConfig.retry;
instance.defaults.retryDelay = retryConfig.retryDelay;

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    if (store.state.user.accessToken) {
      config.headers[tokenName] = store.state.user.accessToken;
    }

    // 保存原始数据，用于重试时恢复
    if (config.data && !config.__originalData) {
      if (config.data instanceof FormData) {
        config.__originalData = config.data;
      } else if (typeof config.data === 'object') {
        // 深拷贝保存原始数据
        config.__originalData = JSON.parse(JSON.stringify(config.data));
      } else {
        config.__originalData = config.data;
      }
    }

    // 对于FormData类型的数据，不进行任何处理
    // 对于普通对象，只过滤掉 null 和 undefined，保留空字符串等有效值
    if (config.data && !(config.data instanceof FormData) && typeof config.data === 'object') {
      // 只过滤掉 null 和 undefined，保留所有其他值（包括空字符串、0、false等）
      const filtered = {};
      let hasData = false;
      for (const [key, value] of Object.entries(config.data)) {
        if (value !== null && value !== undefined) {
          filtered[key] = value;
          hasData = true;
        }
      }
      // 只有当有有效数据时才替换
      if (hasData) {
        config.data = filtered;
      }
    }

    // 处理 application/x-www-form-urlencoded 格式
    if (
      config.data &&
      !(config.data instanceof FormData) &&
      config.headers["Content-Type"] === "application/x-www-form-urlencoded;charset=UTF-8"
    ) {
      config.data = qs.stringify(config.data);
    }

    // 确保 JSON 请求的 Content-Type 正确（axios 会自动序列化对象为 JSON）
    if (config.data && !(config.data instanceof FormData)) {
      const method = (config.method || 'get').toLowerCase();
      if (['post', 'put', 'patch'].includes(method)) {
        // 确保 Content-Type 设置正确
        if (!config.headers["Content-Type"]) {
          config.headers["Content-Type"] = contentType;
        }
        // 调试日志（开发环境）
        if (process.env.NODE_ENV === 'development' && config.url.includes('/login')) {
          console.log('登录请求数据:', JSON.stringify(config.data));
          console.log('Content-Type:', config.headers["Content-Type"]);
        }
      }
    }

    if (debounce.some((item) => config.url.includes(item)))
      loadingInstance = ElLoading.service();

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
instance.interceptors.response.use(
  (response) => {
    if (loadingInstance) loadingInstance.close();

    const { data, config } = response;

    // 特殊处理blob类型的响应（如文件下载）
    if (config.responseType === 'blob') {
      return response;
    }

    // 判断data是否为undefined或null
    if (data === undefined || data === null) {
      ElMessage.error("后端接口返回数据为空");
      return Promise.reject("后端接口返回数据为空");
    }

    // 安全地解构code和msg，避免undefined异常
    const code = data.code !== undefined ? data.code : null;
    const msg = data.msg !== undefined ? data.msg : "未知错误";

    // 操作正常Code数组
    const codeVerificationArray = isArray(successCode)
      ? [...successCode]
      : [...[successCode]];

    // 是否操作正常
    if (code !== null && codeVerificationArray.includes(code)) {
      return data;
    } else {
      // 检查是否是业务逻辑错误（在调用handleCode之前）
      // 扩展匹配模式，包括更多可能的错误消息格式
      const normalizedMsg = msg ? msg.trim() : "";
      const isBusinessError = normalizedMsg && (
        normalizedMsg.includes("已存在") || 
        normalizedMsg.includes("只能有一个") ||
        normalizedMsg.includes("该省市已存在") ||
        normalizedMsg.includes("该省市区已存在") ||
        normalizedMsg.includes("业务逻辑错误") ||
        normalizedMsg.includes("业务验证失败") ||
        normalizedMsg.includes("default类型的策略") ||
        normalizedMsg.includes("city类型的策略") ||
        normalizedMsg.includes("district类型的策略")
      );
      
      // 如果是业务逻辑错误，直接显示警告并reject，不调用handleCode（避免显示错误）
      if (isBusinessError) {
        let cleanMsg = normalizedMsg;
        if (cleanMsg.startsWith("操作失败：")) {
          cleanMsg = cleanMsg.replace("操作失败：", "");
        }
        // 只显示警告，不显示错误
        ElMessage.warning(cleanMsg);
        return Promise.reject(
          `vue-admin-better请求异常拦截:${JSON.stringify({
            url: config.url,
            code,
            msg,
          })}` || "Error"
        );
      }
      
      // 非业务逻辑错误，调用handleCode
      handleCode(code, msg);
      return Promise.reject(
        `vue-admin-better请求异常拦截:${JSON.stringify({
          url: config.url,
          code,
          msg,
        })}` || "Error"
      );
    }
  },
  (error) => {
    if (loadingInstance) loadingInstance.close();

    // 处理undefined或无法解析的错误情况
    if (!error) {
      ElMessage.error("发生未知错误");
      return Promise.reject("发生未知错误");
    }

    const { response, message, config } = error;
    
    // 对于某些错误，不应该重试（如 400 Bad Request, 401 Unauthorized, 403 Forbidden）
    const shouldNotRetry = response && (
      response.status === 400 || 
      response.status === 401 || 
      response.status === 403 ||
      response.status === 422
    );

    // 处理请求重试（只在网络错误或超时等可重试的错误时进行）
    if (config && config.retry && !shouldNotRetry) {
      // 设置当前重试次数
      config.__retryCount = config.__retryCount || 0;

      // 检查是否可以重试
      if (config.__retryCount < config.retry) {
        // 增加重试次数
        config.__retryCount += 1;

        // 创建新的Promise进行重试
        const backoff = new Promise((resolve) => {
          setTimeout(() => {
            console.log(
              `重试请求: ${config.url}, 尝试次数: ${config.__retryCount}`
            );
            resolve();
          }, config.retryDelay || 1000);
        });

        // 重新发起请求，使用保存的原始数据
        return backoff.then(() => {
          // 使用保存的原始数据，避免数据被序列化后的问题
          const retryData = config.__originalData !== undefined 
            ? (config.__originalData instanceof FormData 
                ? config.__originalData 
                : (typeof config.__originalData === 'object' 
                    ? JSON.parse(JSON.stringify(config.__originalData))
                    : config.__originalData))
            : config.data;
          
          const newConfig = {
            ...config,
            data: retryData,
            // 重置重试计数，避免无限循环
            __retryCount: config.__retryCount
          };
          // 清除原始数据标记，让拦截器重新保存
          delete newConfig.__originalData;
          return instance(newConfig);
        });
      }
    }

    if (response && response.data) {
      const { status, data } = response;
      // 检查是否是业务逻辑错误
      const errorMsg = data.msg || message || "未知错误";
      const normalizedErrorMsg = errorMsg ? errorMsg.trim() : "";
      const isBusinessError = normalizedErrorMsg && (
        normalizedErrorMsg.includes("已存在") || 
        normalizedErrorMsg.includes("只能有一个") ||
        normalizedErrorMsg.includes("该省市已存在") ||
        normalizedErrorMsg.includes("该省市区已存在") ||
        normalizedErrorMsg.includes("业务逻辑错误") ||
        normalizedErrorMsg.includes("业务验证失败") ||
        normalizedErrorMsg.includes("default类型的策略") ||
        normalizedErrorMsg.includes("city类型的策略") ||
        normalizedErrorMsg.includes("district类型的策略")
      );
      
      if (isBusinessError) {
        // 移除"操作失败："前缀（如果存在）
        let cleanMsg = normalizedErrorMsg;
        if (cleanMsg.startsWith("操作失败：")) {
          cleanMsg = cleanMsg.replace("操作失败：", "");
        }
        // 只显示警告，不显示错误
        ElMessage.warning(cleanMsg);
      } else {
        handleCode(status, normalizedErrorMsg);
      }
      return Promise.reject(error);
    } else {
      let errorMsg = "后端接口未知异常";

      if (message) {
        if (message === "Network Error") {
          errorMsg = "后端接口连接异常";
        } else if (message.includes("timeout")) {
          errorMsg = "后端接口请求超时";
        } else if (message.includes("Request failed with status code")) {
          const code = message.substr(message.length - 3);
          errorMsg = `后端接口${code}异常`;
        }
      }

      ElMessage.error(errorMsg);
      return Promise.reject(error);
    }
  }
);

export default instance;

