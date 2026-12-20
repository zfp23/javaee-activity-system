package com.pxxy.activity.config;

import com.pxxy.activity.interceptor.JwtInterceptor;
import com.pxxy.activity.interceptor.RoleInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置（CORS 跨域 + 拦截器注册）
 *
 * @author pxxy
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Autowired
    private RoleInterceptor roleInterceptor;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 跨域白名单：仅允许本地前端开发服务器来源（不使用 "*"）
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:5173", "http://127.0.0.1:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 需要放行 JWT 认证的路径：登录/注册、健康检查、文档、静态资源（图片等）
        String[] excludePatterns = {
                "/api/user/login",
                "/api/user/register",
                "/api/health",
                "/v3/api-docs/**",
                "/swagger-ui/**",
                "/swagger-ui.html",
                // 静态资源：上传的图片/附件通过 <img> 直接访问，无法携带 token，必须放行
                "/upload/**",
                "/favicon.ico",
                "/error"
        };
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(excludePatterns);
        registry.addInterceptor(roleInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(excludePatterns);
    }
}
