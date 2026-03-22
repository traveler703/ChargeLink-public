package com.chargelink.chargelink.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Spring Security 配置类
 * 配置允许访问Swagger UI和API端点
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF保护（开发环境）
            .csrf(csrf -> csrf.disable())
            
            // 配置授权规则
            .authorizeHttpRequests(authz -> authz
                // 允许访问Swagger相关路径
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                // 开发环境：允许访问所有API端点（仅用于测试）
                .requestMatchers("/api/**").permitAll()
                // 允许访问根路径
                .requestMatchers("/").permitAll()
                // 其他所有请求都需要认证
                .anyRequest().authenticated()
            )
            
            // 禁用默认登录页面
            .formLogin(form -> form.disable())
            
            // 禁用HTTP Basic认证
            .httpBasic(basic -> basic.disable())
            // 启用 CORS 支持
            .cors(cors -> cors.configurationSource(corsConfigurationSource));

        return http.build();
    }
}
