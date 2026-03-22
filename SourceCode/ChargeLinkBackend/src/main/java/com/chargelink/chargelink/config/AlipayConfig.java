package com.chargelink.chargelink.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * 支付宝配置类
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {
    
    /**
     * 支付宝网关地址
     */
    private String serverUrl;
    
    /**
     * 应用ID
     */
    private String appId;
    
    /**
     * 应用私钥
     */
    private String privateKey;
    
    /**
     * 支付宝公钥
     */
    private String alipayPublicKey;
    
    /**
     * 异步通知地址
     */
    private String notifyUrl;
    
    /**
     * 同步跳转地址
     */
    private String returnUrl;
    
    /**
     * 初始化后验证配置
     */
    @PostConstruct
    public void validateConfig() {
        log.info("========== 支付宝配置验证 ==========");
        log.info("serverUrl: {}", serverUrl);
        log.info("appId: {}", appId);
        log.info("privateKey 是否为空: {}", privateKey == null || privateKey.isEmpty());
        log.info("privateKey 长度: {}", privateKey != null ? privateKey.length() : 0);
        if (privateKey != null && !privateKey.isEmpty()) {
            log.info("privateKey 前50个字符: {}", privateKey.substring(0, Math.min(50, privateKey.length())));
        }
        log.info("alipayPublicKey 是否为空: {}", alipayPublicKey == null || alipayPublicKey.isEmpty());
        log.info("alipayPublicKey 长度: {}", alipayPublicKey != null ? alipayPublicKey.length() : 0);
        log.info("notifyUrl: {}", notifyUrl);
        log.info("returnUrl: {}", returnUrl);
        log.info("====================================");
    }
}

