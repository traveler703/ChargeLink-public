const accessTokens = {
  '13315678901': "admin-accessToken",  // 手机号作为key
  '13800138000': "editor-accessToken",
  '13912345678': "test-accessToken",
};

module.exports = [
  {
    url: "/login",
    type: "post",
    response(config) {
      const { phoneNumber } = config.body;  // 改为phoneNumber，匹配前端字段
      const accessToken = accessTokens[phoneNumber];  // 用phoneNumber查找token
      
      if (!accessToken) {
        return {
          code: 500,
          msg: "手机号或密码不正确。",  // 错误信息也改为手机号
        };
      }
      return {
        code: 200,
        msg: "success",
        data: { accessToken },
      };
    },
  },
  {
    url: "/register",
    type: "post",
    response() {
      return {
        code: 200,
        msg: "模拟注册成功",
      };
    },
  },
  {
    url: "/userInfo",
    type: "post",
    response(config) {
      const { accessToken } = config.body;
      let permissions = ["admin"];
      let username = "admin";
      let phoneNumber = "13315678901";  // 添加手机号字段
      
      if ("admin-accessToken" === accessToken) {
        permissions = ["admin"];
        username = "admin";
        phoneNumber = "13315678901";
      }
      if ("editor-accessToken" === accessToken) {
        permissions = ["editor"];
        username = "editor";
        phoneNumber = "13800138000";
      }
      if ("test-accessToken" === accessToken) {
        permissions = ["admin", "editor"];
        username = "test";
        phoneNumber = "13912345678";
      }
      
      return {
        code: 200,
        msg: "success",
        data: {
          permissions,
          username,
          phoneNumber,  // 返回手机号信息
          "avatar|1": [
            "https://gcore.jsdelivr.net/gh/zxwk1998/image/avatar/avatar_1.png",
            "https://gcore.jsdelivr.net/gh/zxwk1998/image/avatar/avatar_2.png",
            "https://gcore.jsdelivr.net/gh/zxwk1998/image/avatar/avatar_3.png",
            "https://gcore.jsdelivr.net/gh/zxwk1998/image/avatar/avatar_4.png",
          ],
        },
      };
    },
  },
  {
    url: "/logout",
    type: "post",
    response() {
      return {
        code: 200,
        msg: "success",
      };
    },
  },
];