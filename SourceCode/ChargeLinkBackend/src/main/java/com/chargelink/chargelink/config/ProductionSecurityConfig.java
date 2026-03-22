package com.chargelink.chargelink.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 生产环境安全配置
 * 只有在生产环境(profile=prod)时才会生效
 */
@Configuration
@EnableWebSecurity
@Profile("prod")  // 只在生产环境生效
public class ProductionSecurityConfig {

    @Bean
    public SecurityFilterChain productionFilterChain(HttpSecurity http) throws Exception {
        http
            // 启用CSRF保护（生产环境）
            .csrf(csrf -> {})  // 默认启用CSRF
            
            // 配置授权规则
            .authorizeHttpRequests(authz -> authz
                // 允许访问Swagger相关路径（生产环境建议关闭）
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").denyAll()
                
                // 公开API（不需要认证的接口）
                .requestMatchers("/api/public/**").permitAll()
                
                // 需要认证的API
                .requestMatchers("/api/tasks/**").authenticated()
                .requestMatchers("/api/users/**").authenticated()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                
                // 其他所有请求都需要认证
                .anyRequest().authenticated()
            )
            
            // 启用表单登录
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard")
                .permitAll()
            )
            
            // 启用HTTP Basic认证（用于API调用）
            .httpBasic(basic -> basic.realmName("ChargeLink API"));

        return http.build();
    }
}
