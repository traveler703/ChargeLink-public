package com.chargelink.chargelink.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    // 配置 API 文档的基本信息（标题、版本、描述等）
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // 设置文档整体信息
                .info(new Info()
                        .title("Chargelink 项目 API 文档") // 文档标题
                        .version("1.0.0") // 接口版本
                        .description("Chargelink 项目的所有接口说明，包含任务管理等模块")); // 文档描述
        // 若需要指定扫描的 Controller 包（默认扫描所有 @RestController），可额外配置，一般无需手动指定
    }
}