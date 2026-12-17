package com.pxxy.activity.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 文件上传配置：静态资源映射
 *
 * 上传的文件保存在磁盘 upload 目录，通过 URL /upload/** 访问。
 *
 * @author pxxy
 */
@Configuration
public class FileConfig implements WebMvcConfigurer {

    /** 上传根目录（磁盘绝对路径） */
    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 解析为绝对路径
        File dir = new File(uploadDir);
        if (!dir.isAbsolute()) {
            dir = new File(System.getProperty("user.dir"), uploadDir);
        }
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 将 /upload/** 映射到磁盘 upload 目录
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + dir.getAbsolutePath() + File.separator);
    }
}
