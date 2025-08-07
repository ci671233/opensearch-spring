package com.example.opensearch.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 프론트엔드 정적 파일들을 서빙
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/frontend/");
        
        // CSS, JS, 이미지 파일들
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/frontend/");
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/frontend/");
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/frontend/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 루트 경로를 index.html로 리다이렉트
        registry.addViewController("/").setViewName("forward:/index.html");
    }
} 