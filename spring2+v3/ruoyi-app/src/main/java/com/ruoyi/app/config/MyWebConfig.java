package com.ruoyi.app.config;

import com.ruoyi.app.interceptor.MyTokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MyWebConfig implements WebMvcConfigurer {

    @Autowired
    private MyTokenInterceptor myTokenInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(myTokenInterceptor)
                .addPathPatterns("/api/**", "/prod-api/api/**"); // 拦截 App 接口路径
    }
}