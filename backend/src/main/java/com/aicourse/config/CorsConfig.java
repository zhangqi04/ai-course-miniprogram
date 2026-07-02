package com.aicourse.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

/**
 * 跨域（CORS）配置
 *
 * 【重要说明】
 * ① uni-app 微信小程序原生端（uni.request）由微信客户端发起请求，
 *    不经过浏览器，不受 CORS 机制约束，本配置对小程序原生包无任何作用。
 * ② 本配置仅作用于以下两种场景：
 *    - uni-app 编译为 H5 网页版（浏览器发起跨域请求时）
 *    - HBuilderX 内置浏览器预览 / 本地开发联调
 *
 * 【上线前必改】
 *    将 application-prod.yml 中 cors.allowed-origins 替换为实际 H5 部署域名，
 *    并删除所有 localhost / 127.0.0.1 条目，避免本地地址被信任。
 */
@Configuration
@ConfigurationProperties(prefix = "cors")
public class CorsConfig implements WebMvcConfigurer {

    /**
     * 允许跨域的来源列表，通过 @ConfigurationProperties 从配置文件绑定。
     * 开发环境见 application-dev.yml，生产环境见 application-prod.yml。
     * 支持 Ant 通配符（*），如 http://localhost:* 可匹配任意端口。
     */
    private List<String> allowedOrigins = new ArrayList<>();

    public void setAllowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    public List<String> getAllowedOrigins() {
        return allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // 仅允许白名单内的源跨域（H5 版本 / HBuilderX 预览使用）
                // ★ 上线替换为实际 H5 部署域名，见 application-prod.yml
                .allowedOriginPatterns(allowedOrigins.toArray(new String[0]))
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                // 暴露 Authorization 头，使前端可读取 Token
                .exposedHeaders("Authorization")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
