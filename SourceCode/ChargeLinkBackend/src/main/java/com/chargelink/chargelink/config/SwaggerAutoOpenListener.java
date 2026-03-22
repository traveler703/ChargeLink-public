package com.chargelink.chargelink.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

/**
 * 应用启动完成后自动打开Swagger UI界面
 */
@Component
public class SwaggerAutoOpenListener {

    private final Environment environment;

    public SwaggerAutoOpenListener(Environment environment) {
        this.environment = environment;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void openSwaggerUI() {
        // 获取服务器端口
        String port = environment.getProperty("server.port", "8081");

        // 构建Swagger UI URL
        String swaggerUrl = "http://localhost:" + port + "/swagger-ui/index.html";

        System.out.println("🚀 应用启动成功！");
        System.out.println("📖 Swagger UI 地址: " + swaggerUrl);
        System.out.println("🌐 正在自动打开浏览器...");


    }
}
