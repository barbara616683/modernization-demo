package com.kgi.account.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS 配置
 * 
 * 配置跨域資源共享（CORS）政策，允許前端應用程式存取 API
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    
    /**
     * 配置 CORS 映射
     * 
     * 允許所有來源、所有方法、所有標頭的跨域請求
     * 注意：生產環境應該限制允許的來源
     * 
     * @param registry CORS 註冊表
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("*")
                .allowedHeaders("*");
    }
}
