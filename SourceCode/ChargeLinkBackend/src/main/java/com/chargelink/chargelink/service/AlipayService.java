package com.chargelink.chargelink.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeWapPayModel;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeWapPayResponse;
import com.alipay.api.internal.util.AlipaySignature;
import com.chargelink.chargelink.config.AlipayConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Map;
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.asn1.pkcs.PKCSObjectIdentifiers;
import org.bouncycastle.asn1.pkcs.RSAPrivateKey;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.bouncycastle.asn1.DERNull;

/**
 * 支付宝支付服务
 */
@Slf4j
@Service
public class AlipayService {

    @Autowired
    private AlipayConfig alipayConfig;

    private AlipayClient alipayClient;
    
    /**
     * 清除AlipayClient实例，强制重新创建（用于配置更新后）
     */
    public void resetAlipayClient() {
        log.info("清除AlipayClient实例，下次调用时将重新创建");
        this.alipayClient = null;
    }
    
    /**
     * 获取当前配置的notify URL（用于检查配置）
     */
    public String getNotifyUrlFromConfig() {
        return alipayConfig != null ? alipayConfig.getNotifyUrl() : null;
    }

    /**
     * 格式化私钥（去除PEM头尾标记和换行符）
     */
    private String formatPrivateKey(String privateKey) {
        if (privateKey == null) {
            return null;
        }
        return privateKey
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                .replace("-----END RSA PRIVATE KEY-----", "")
                .replaceAll("\\s+", "") // 去除所有空白字符（包括换行符、空格、制表符等）
                .trim();
    }
    
    /**
     * 验证并转换私钥格式（自动检测PKCS1格式并转换为PKCS8）
     * @param privateKey Base64编码的私钥
     * @return 返回PKCS8格式的Base64编码私钥
     */
    private String validateAndConvertPrivateKey(String privateKey) {
        try {
            if (privateKey == null || privateKey.isEmpty()) {
                throw new RuntimeException("私钥为空");
            }
            
            // 尝试解码Base64
            byte[] keyBytes;
            try {
                keyBytes = Base64.getDecoder().decode(privateKey);
                log.debug("私钥Base64解码成功，字节长度: {}", keyBytes.length);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("私钥Base64解码失败: " + e.getMessage());
            }
            
            // 尝试解析为PKCS8格式
            try {
                PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                PrivateKey pk = keyFactory.generatePrivate(keySpec);
                log.info("私钥已经是PKCS8格式，可以直接使用");
                return privateKey; // 已经是PKCS8格式，直接返回
            } catch (Exception e) {
                log.info("私钥不是PKCS8格式，尝试解析为PKCS1格式并自动转换...");
                
                // 尝试解析为PKCS1格式（RSA Private Key）
                try {
                    // 使用Bouncy Castle解析PKCS1
                    RSAPrivateKey rsaPrivateKey = RSAPrivateKey.getInstance(keyBytes);
                    log.info("检测到私钥是PKCS1格式，正在自动转换为PKCS8格式...");
                    
                    // 转换为PKCS8格式
                    AlgorithmIdentifier algId = new AlgorithmIdentifier(PKCSObjectIdentifiers.rsaEncryption, DERNull.INSTANCE);
                    PrivateKeyInfo pkInfo = new PrivateKeyInfo(algId, rsaPrivateKey);
                    byte[] pkcs8Bytes = pkInfo.getEncoded("DER");
                    String pkcs8Base64 = Base64.getEncoder().encodeToString(pkcs8Bytes);
                    
                    // 验证转换后的私钥
                    PKCS8EncodedKeySpec pkcs8Spec = new PKCS8EncodedKeySpec(pkcs8Bytes);
                    KeyFactory kf = KeyFactory.getInstance("RSA");
                    PrivateKey pkcs8Key = kf.generatePrivate(pkcs8Spec);
                    
                    log.info("私钥已成功从PKCS1格式转换为PKCS8格式（长度: {} -> {}）", 
                            privateKey.length(), pkcs8Base64.length());
                    return pkcs8Base64;
                } catch (Exception e2) {
                    log.error("私钥既不是PKCS8也不是PKCS1格式: {}", e2.getMessage());
                    throw new RuntimeException("私钥格式不支持。请确保私钥是PKCS8或PKCS1格式的Base64编码字符串。");
                }
            }
        } catch (Exception e) {
            log.error("验证和转换私钥格式时发生异常", e);
            throw new RuntimeException("私钥格式处理失败: " + e.getMessage());
        }
    }

    /**
     * 格式化公钥（去除PEM头尾标记和换行符）
     */
    private String formatPublicKey(String publicKey) {
        if (publicKey == null) {
            return null;
        }
        return publicKey
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "") // 去除所有空白字符
                .trim();
    }

    /**
     * 获取AlipayClient实例（懒加载）
     */
    private AlipayClient getAlipayClient() {
        if (alipayClient == null) {
            String rawPrivateKey = alipayConfig.getPrivateKey();
            String rawPublicKey = alipayConfig.getAlipayPublicKey();
            
            log.info("原始私钥是否为空: {}", rawPrivateKey == null || rawPrivateKey.isEmpty());
            log.info("原始私钥长度: {}", rawPrivateKey != null ? rawPrivateKey.length() : 0);
            log.info("原始私钥前100个字符: {}", rawPrivateKey != null && rawPrivateKey.length() > 100 
                    ? rawPrivateKey.substring(0, 100) : rawPrivateKey);
            
            String formattedPrivateKey = formatPrivateKey(rawPrivateKey);
            String formattedPublicKey = formatPublicKey(rawPublicKey);
            
            log.info("格式化后的私钥是否为空: {}", formattedPrivateKey == null || formattedPrivateKey.isEmpty());
            log.info("格式化后的私钥长度: {}", formattedPrivateKey != null ? formattedPrivateKey.length() : 0);
            log.info("格式化后的公钥长度: {}", formattedPublicKey != null ? formattedPublicKey.length() : 0);
            if (formattedPublicKey != null && formattedPublicKey.length() > 0) {
                log.info("格式化后的公钥前50个字符: {}", formattedPublicKey.substring(0, Math.min(50, formattedPublicKey.length())));
            }
            
            if (formattedPrivateKey == null || formattedPrivateKey.isEmpty()) {
                throw new RuntimeException("私钥不能为空，请检查配置文件中的alipay.private-key配置");
            }
            if (formattedPublicKey == null || formattedPublicKey.isEmpty()) {
                throw new RuntimeException("公钥不能为空，请检查配置文件中的alipay.alipay-public-key配置");
            }
            
            // 验证并自动转换私钥格式（PKCS1自动转换为PKCS8）
            log.info("开始验证和转换私钥格式...");
            formattedPrivateKey = validateAndConvertPrivateKey(formattedPrivateKey);
            log.info("私钥格式处理完成，开始创建AlipayClient...");
            try {
                alipayClient = new DefaultAlipayClient(
                        alipayConfig.getServerUrl(),
                        alipayConfig.getAppId(),
                        formattedPrivateKey,
                        "json",
                        "UTF-8",
                        formattedPublicKey,
                        "RSA2"
                );
                log.info("AlipayClient创建成功");
            } catch (Exception e) {
                log.error("创建AlipayClient失败，尝试使用带PEM头尾的格式...", e);
                // 如果失败，尝试添加PEM头尾标记
                String pemPrivateKey = "-----BEGIN PRIVATE KEY-----\n" + 
                                     formattedPrivateKey.replaceAll("(.{64})", "$1\n") + 
                                     "\n-----END PRIVATE KEY-----";
                log.info("尝试使用PEM格式私钥，长度: {}", pemPrivateKey.length());
                alipayClient = new DefaultAlipayClient(
                        alipayConfig.getServerUrl(),
                        alipayConfig.getAppId(),
                        pemPrivateKey,
                        "json",
                        "UTF-8",
                        formattedPublicKey,
                        "RSA2"
                );
                log.info("使用PEM格式私钥创建AlipayClient成功");
            }
        }
        return alipayClient;
    }

    /**
     * 创建APP支付订单
     * @param outTradeNo 商户订单号
     * @param totalAmount 订单总金额
     * @param subject 订单标题
     * @param body 订单描述
     * @return 支付订单字符串（用于移动端调起支付宝）
     */
    public String createAppPayOrder(String outTradeNo, BigDecimal totalAmount, String subject, String body) {
        try {
            log.info("创建支付宝APP支付订单, outTradeNo: {}, totalAmount: {}, subject: {}", 
                    outTradeNo, totalAmount, subject);

            AlipayClient client = getAlipayClient();
            AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();

            // 设置业务参数
            AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
            model.setOutTradeNo(outTradeNo);
            model.setTotalAmount(totalAmount.toString());
            model.setSubject(subject);
            model.setBody(body);
            model.setProductCode("QUICK_MSECURITY_PAY"); // 固定值，表示移动支付

            request.setBizModel(model);
            
            // 设置notify_url和return_url
            // 注意：沙箱环境下，即使notify_url是内网地址，也尝试设置
            // 支付宝沙箱环境对notify_url的验证相对宽松
            String notifyUrl = alipayConfig.getNotifyUrl();
            if (notifyUrl != null && !notifyUrl.isEmpty()) {
                request.setNotifyUrl(notifyUrl);
                log.info("设置notify_url: {}", notifyUrl);
            } else {
                log.warn("⚠️ notify_url未配置，支付回调可能无法正常接收");
            }
            
            String returnUrl = alipayConfig.getReturnUrl();
            if (returnUrl != null && !returnUrl.isEmpty()) {
                request.setReturnUrl(returnUrl);
                log.info("设置return_url: {}", returnUrl);
            } else {
                log.warn("⚠️ return_url未配置");
            }

            // 调用SDK生成订单
            AlipayTradeAppPayResponse response = client.sdkExecute(request);
            
            if (response.isSuccess()) {
                String orderString = response.getBody();
                log.info("支付宝支付订单创建成功, outTradeNo: {}", outTradeNo);
                log.info("订单字符串长度: {}", orderString != null ? orderString.length() : 0);
                if (orderString != null && orderString.length() > 0) {
                    log.info("订单字符串前200个字符: {}", 
                            orderString.substring(0, Math.min(200, orderString.length())));
                }
                return orderString;
            } else {
                log.error("支付宝支付订单创建失败, outTradeNo: {}", outTradeNo);
                log.error("错误代码: {}", response.getCode());
                log.error("错误信息: {}", response.getMsg());
                log.error("子错误代码: {}", response.getSubCode());
                log.error("子错误信息: {}", response.getSubMsg());
                throw new RuntimeException("创建支付宝支付订单失败: " + response.getMsg());
            }
        } catch (AlipayApiException e) {
            log.error("创建支付宝支付订单异常, outTradeNo: {}", outTradeNo, e);
            throw new RuntimeException("创建支付宝支付订单异常: " + e.getMessage());
        }
    }

    /**
     * 创建电脑网站支付
     * 
     * @param outTradeNo 商户订单号
     * @param totalAmount 订单金额
     * @param subject 订单标题
     * @param notifyUrl 异步通知地址（可选）
     * @param returnUrl 同步跳转地址（可选）
     * @return 支付页面HTML或错误信息
     * @throws AlipayApiException 支付宝API异常
     */
    public String createPagePay(
            String outTradeNo,
            double totalAmount,
            String subject,
            String notifyUrl,
            String returnUrl) throws AlipayApiException {
        
        log.info("创建支付宝电脑网站支付, outTradeNo: {}, totalAmount: {}, subject: {}", 
                outTradeNo, totalAmount, subject);

        // 创建请求对象
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        
        // 设置业务参数
        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(outTradeNo);
        model.setTotalAmount(String.format("%.2f", totalAmount));
        model.setSubject(subject);
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        
        request.setBizModel(model);
        
        // 设置异步通知地址
        if (notifyUrl != null && !notifyUrl.isEmpty()) {
            request.setNotifyUrl(notifyUrl);
            log.info("设置notify_url: {}", notifyUrl);
        }
        
        // 设置同步跳转地址
        if (returnUrl != null && !returnUrl.isEmpty()) {
            request.setReturnUrl(returnUrl);
            log.info("设置return_url: {}", returnUrl);
        }
        
        // 执行请求，返回支付页面HTML
        AlipayTradePagePayResponse response = getAlipayClient().pageExecute(request);
        
        if (response.isSuccess()) {
            // 返回支付页面的HTML内容，这是一个表单，提交后跳转到支付宝
            log.info("支付宝支付页面HTML创建成功, outTradeNo: {}", outTradeNo);
            return response.getBody();
        } else {
            log.error("支付宝支付页面HTML创建失败, outTradeNo: {}", outTradeNo);
            log.error("错误代码: {}", response.getCode());
            log.error("错误信息: {}", response.getMsg());
            throw new AlipayApiException("支付宝接口调用失败: " + response.getMsg());
        }
    }
    
    /**
     * 获取支付链接（直接返回可访问的URL）
     * 
     * @param outTradeNo 商户订单号
     * @param totalAmount 订单金额
     * @param subject 订单标题
     * @param notifyUrl 异步通知地址（可选）
     * @param returnUrl 同步跳转地址（可选）
     * @return 支付链接URL
     * @throws AlipayApiException 支付宝API异常
     */
    public String getPayUrl(
            String outTradeNo,
            double totalAmount,
            String subject,
            String notifyUrl,
            String returnUrl) throws AlipayApiException {
        
        log.info("获取支付宝支付链接, outTradeNo: {}, totalAmount: {}, subject: {}", 
                outTradeNo, totalAmount, subject);

        // 创建请求对象
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        
        // 设置业务参数
        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(outTradeNo);
        model.setTotalAmount(String.format("%.2f", totalAmount));
        model.setSubject(subject);
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        
        request.setBizModel(model);
        
        // 设置异步通知地址
        if (notifyUrl != null && !notifyUrl.isEmpty()) {
            request.setNotifyUrl(notifyUrl);
            log.info("设置notify_url: {}", notifyUrl);
        }
        
        // 设置同步跳转地址
        if (returnUrl != null && !returnUrl.isEmpty()) {
            request.setReturnUrl(returnUrl);
            log.info("设置return_url: {}", returnUrl);
        }
        
        // 执行请求，使用GET方式获取支付URL
        AlipayTradePagePayResponse response = getAlipayClient().pageExecute(request, "GET");
        
        if (response.isSuccess()) {
            // 返回支付链接
            log.info("支付宝支付链接创建成功, outTradeNo: {}", outTradeNo);
            return response.getBody();
        } else {
            log.error("支付宝支付链接创建失败, outTradeNo: {}", outTradeNo);
            log.error("错误代码: {}", response.getCode());
            log.error("错误信息: {}", response.getMsg());
            throw new AlipayApiException("支付宝接口调用失败: " + response.getMsg());
        }
    }

    /**
     * 验证支付宝异步通知签名
     * @param params 支付宝回调参数
     * @return 验证是否通过
     */
    public boolean verifyNotify(Map<String, String> params) {
        try {
            String formattedPublicKey = formatPublicKey(alipayConfig.getAlipayPublicKey());
            boolean signVerified = AlipaySignature.rsaCheckV1(
                    params,
                    formattedPublicKey,
                    "UTF-8",
                    "RSA2"
            );
            
            if (signVerified) {
                log.info("支付宝异步通知签名验证成功");
                return true;
            } else {
                log.warn("支付宝异步通知签名验证失败");
                return false;
            }
        } catch (AlipayApiException e) {
            log.error("支付宝异步通知签名验证异常", e);
            return false;
        }
    }

    /**
     * 创建移动H5支付（手机网站支付）
     * 返回可以直接在浏览器中打开的支付URL
     * 
     * @param outTradeNo 商户订单号
     * @param totalAmount 订单金额
     * @param subject 订单标题
     * @param body 订单描述（可选）
     * @return 支付URL（可直接在浏览器中打开）
     * @throws AlipayApiException 支付宝API异常
     */
    public String createWapPayUrl(
            String outTradeNo,
            BigDecimal totalAmount,
            String subject,
            String body) throws AlipayApiException {
        
        log.info("创建支付宝移动H5支付, outTradeNo: {}, totalAmount: {}, subject: {}", 
                outTradeNo, totalAmount, subject);

        // 创建请求对象
        AlipayTradeWapPayRequest request = new AlipayTradeWapPayRequest();
        
        // 设置业务参数
        AlipayTradeWapPayModel model = new AlipayTradeWapPayModel();
        model.setOutTradeNo(outTradeNo);
        model.setTotalAmount(totalAmount.toString());
        model.setSubject(subject);
        if (body != null && !body.isEmpty()) {
            model.setBody(body);
        }
        model.setProductCode("QUICK_WAP_WAY"); // 手机网站支付产品码
        
        request.setBizModel(model);
        
        // 设置异步通知地址
        String notifyUrl = alipayConfig.getNotifyUrl();
        if (notifyUrl != null && !notifyUrl.isEmpty()) {
            request.setNotifyUrl(notifyUrl);
            log.info("✅ 设置notify_url: {}", notifyUrl);
        } else {
            log.warn("⚠️ notify_url未配置，支付回调将无法接收！请检查配置文件中的 alipay.notify-url 配置");
        }
        
        // 设置同步跳转地址
        String returnUrl = alipayConfig.getReturnUrl();
        if (returnUrl != null && !returnUrl.isEmpty()) {
            request.setReturnUrl(returnUrl);
            log.info("设置return_url: {}", returnUrl);
        }
        
        // 执行请求，使用GET方式获取支付URL
        AlipayTradeWapPayResponse response = getAlipayClient().pageExecute(request, "GET");
        
        if (response.isSuccess()) {
            // 返回支付链接
            String payUrl = response.getBody();
            log.info("支付宝移动H5支付链接创建成功, outTradeNo: {}, payUrl长度: {}", outTradeNo, payUrl != null ? payUrl.length() : 0);
            return payUrl;
        } else {
            log.error("支付宝移动H5支付链接创建失败, outTradeNo: {}", outTradeNo);
            log.error("错误代码: {}", response.getCode());
            log.error("错误信息: {}", response.getMsg());
            throw new AlipayApiException("支付宝接口调用失败: " + response.getMsg());
        }
    }

    /**
     * 验证支付状态
     * @param tradeStatus 交易状态
     * @return 是否支付成功
     */
    public boolean isPaymentSuccess(String tradeStatus) {
        // TRADE_SUCCESS: 交易成功
        // TRADE_FINISHED: 交易结束，不可退款
        return "TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus);
    }
}

