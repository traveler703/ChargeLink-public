package com.chargelink.chargelink;

import com.alipay.api.AlipayApiException;
import com.chargelink.chargelink.config.AlipayConfig;
import com.chargelink.chargelink.service.AlipayService;

import java.lang.reflect.Field;
import java.util.UUID;

/**
 * 支付宝支付示例程序
 */
public class TestAlipayWebPaymentUrl {

    // 使用沙箱环境配置
    private static final String SERVER_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private static final String APP_ID = "2021000149611133";

    // 请使用新生成的密钥对替换下面的配置
    private static final String APP_PRIVATE_KEY = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQCTO7ctpS/r9lHb8Y7CSdq86QvC4K7/Uks1vuSQ6YJItfycKfjjzlBUpNz806eH2f740AZfkHpsLInvTNsTygBFAUF/0k0qM3Jrl4D7xwwdDRvz55iZhinuaFY+8iskvTIqxVlk189+LQWuPop8fm7pGb5/XOlcIT4slUwjpo/ksR5uVKLMXEuXeGN0RJkW4qC5MbXf1jeLM3ZyGLs+5sKFOHWxnnbFuyHo1F3vNFZRGSA1gfQnIlf/WNZ+st6GRjqgEkKF5zzKdCmQlM+WE1bYCkR5FPVc8LGhr3wXi521OAFCc1A8XVxfssRZoN2vLW7OKZeKp2jW2DyyxywB+u3PAgMBAAECggEAWdTLdMweqweE9n8xrRVGopBGHsbbvuhE/yvTZR8z4I047Ucmlkeg96QHOTMiOl8llEXIPbJ3H10lY54u5KoQ9AlKH2T+s8rj+wVbK0NM/sSq02vwzWrwVofOZ2V2MVpGK5ZxbnfGH6P0nVWHRWIW5Z5Rfn//2bhmqOkGpZHQpaUDmUl/rUH16RyX6tjxwtw2VKUXabP7aEd5Bc2RK2EHmGmunze69IyUg7UwDLLFow4/tjZoGCmJYnwPkFMlGqady5XTRh8sxfiJcSXrmlyyO0duxGAD/jvqKcWpMj774wFNjNuOp8sCVto/X3HWPmHuQ24eoJvN+iGBBNE720OgQQKBgQDjggTPjLgewGlBAKMdFyv3QbGD2wGRK88bxjkisvupTINHT2+VGw01+vF7vw7KepM72tXWwVAFqatOkuf1dVu2qMR8PXQjyNzOyt2CKMz+DqOe1SKEIVpph9DJo6unAPN2z0InSuRngSvUoLp0G6idtKym7Hxek7rXtD/ocSVdPwKBgQClrBCQm/bE9pfkhR2/etDkB21FHjnPnTtlqYoK/KkZFZBmbEiax4FXpsjuL8Ujn5evcXAcbwsMYjeM1eR1gcbNCjfssmDR6IzR++vmANTrwbht0Gl4bWJeptkvWSAJVbLzR3u180r5izRfJhoKxTzM3Yj2hBu1mW7jPo/dPfD7cQKBgBV+w1WYxgyhwVAS71ZgShcibdM3bf55VSgaomtU3dIxGHY0WyaLV8Qx4X7/njYjPqX5FxsjSJxAW58g4ime3Pt1FptmcwKuh65CHIufrz6Rw4POP2Scgh5WZrOmcyFkRZyEGIv913awDaQZS4SM2HGOEIH09gs5if23WhJsHkuhAoGAVvCs4LZ4EXS20R1qNwnkhUXAef0aqXEBsp/96TYeJyPB234Hu/HmVnEYEKbQ9ZjSqScGhmVfjugb7rRwZ5nrEb7DCluxo3Y+MBPb/5+AHRhUCIzOTHxamwFECCzlOwDWIATrTtiWB86ddTExiWVoOronHfbF887I+kfih1/yDoECgYBHa0QxTnxAIUSoaoYPuj4Ex0+5USouj3Mp4FB/AamDRZPva38SAQ450Wk1HU0W7YGiT5pbOIVQvKkFy8YtYQDz6wcSlrUiS0cU1yDBsSKCFl4SXtQ2Pl0ND2fWbZ4dH5ypEz0BBDw15ocubKpryNit0V3Z/BEBSJpPwj48x1Ddow==";
    private static final String ALIPAY_PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAlxfkbXiifStCCAKgFiLabB1UBJ3pMlTkEj2Uz//d76GnAyK5Y9ams6FSvufXt+sA4hIdrHka8zfz5TgIVfU4FwLWBDTn3rhgvx8rsAYnthUSf6b+0W0EO6DIhDQlijm1Twhaa6X2JtR3m4Pm0Os1sCi4NNH7wUP8CZ/9x+0pJ2u1FVaa838/XDTEMtfEKycgf+xMVhDYd5rj4uy0ZlAkBKGu8I2jZD0cdvIblWYI3+YInkIPoyhH5SzP+b4h3y1gvejoWkbAUMcihIpYEF79jIc5i3JPuU2MiVC/Qg74kRkKv9wdjl49LCzy/atccoL3v7t9AYyZj1uurFNkNXcYgQIDAQAB";

    private static final String NOTIFY_URL = "http://100.80.67.220:8080/api/payment/alipay/notify";
    private static final String RETURN_URL = "http://100.80.67.220:8080/payment/return";

    public static void main(String[] args) {
        try {
            // 创建支付宝配置
            AlipayConfig alipayConfig = new AlipayConfig();
            alipayConfig.setServerUrl(SERVER_URL);
            alipayConfig.setAppId(APP_ID);
            alipayConfig.setPrivateKey(APP_PRIVATE_KEY);
            alipayConfig.setAlipayPublicKey(ALIPAY_PUBLIC_KEY);
            alipayConfig.setNotifyUrl(NOTIFY_URL);
            alipayConfig.setReturnUrl(RETURN_URL);

            // 创建支付宝服务实例
            // 注意：使用前请在AlipayService.java中设置正确的APP_ID
            AlipayService alipayService = new AlipayService();
            
            // 使用反射设置 alipayConfig 字段
            Field configField = AlipayService.class.getDeclaredField("alipayConfig");
            configField.setAccessible(true);
            configField.set(alipayService, alipayConfig);
            
            // 生成商户订单号（实际应用中应该使用数据库生成的唯一订单号）
            String outTradeNo = "ORDER_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
            
            // 订单金额（单位：元）
            double totalAmount = 0.01; // 示例：0.01元
            
            // 订单标题
            String subject = "测试订单";
            
            // 异步通知地址（可选，接收支付宝的异步通知）
            String notifyUrl = NOTIFY_URL;
            
            // 同步跳转地址（可选，支付完成后跳转的页面）
            String returnUrl = RETURN_URL;
            
            System.out.println("正在创建支付宝支付订单...");
            System.out.println("订单号: " + outTradeNo);
            System.out.println("订单金额: " + totalAmount + " 元");
            System.out.println("订单标题: " + subject);
            System.out.println();
            
            // 方式1: 获取支付链接（推荐，直接返回URL）
            String payUrl = alipayService.getPayUrl(outTradeNo, totalAmount, subject, notifyUrl, returnUrl);
            
            System.out.println("=== 支付宝支付链接 ===");
            System.out.println(payUrl);
            System.out.println();
            System.out.println("请将上述链接复制到浏览器中打开，即可进行支付。");
            
            // 方式2: 如果需要HTML表单（用于网页中直接提交）
            // String htmlForm = alipayService.createPagePay(outTradeNo, totalAmount, subject, notifyUrl, returnUrl);
            // System.out.println(htmlForm);
            
        } catch (AlipayApiException e) {
            System.err.println("创建支付订单失败: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

