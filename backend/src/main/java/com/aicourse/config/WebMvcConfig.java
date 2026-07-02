package com.aicourse.config;

import com.aicourse.interceptor.AdminAuthInterceptor;
import com.aicourse.interceptor.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * MVC 配置：注册用户端鉴权拦截器 + 管理端鉴权拦截器
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final AdminAuthInterceptor adminAuthInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // ---- 小程序用户端拦截器 ----
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                // 不拦截 admin 前缀（由独立的管理端拦截器处理）
                .excludePathPatterns("/api/admin/**")
                .excludePathPatterns(
                        "/api/user/login",
                        "/api/landing",
                        "/api/trial-lessons",
                        "/api/trial-lessons/*",
                        "/api/course/config",
                        "/api/course/syllabus",
                        "/api/reviews",
                        "/api/qrcodes",
                        "/api/actions",
                        "/api/coupons",          // 优惠券列表无需登录即可浏览
                        "/api/contacts",          // 留资提交无需登录（匿名用户也可留资）
                        "/api/channels"           // 来源渠道列表无需登录
                );

        // ---- 管理端拦截器 ----
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/api/admin/**")
                .excludePathPatterns("/api/admin/login");   // 登录接口本身免鉴权
    }
}
