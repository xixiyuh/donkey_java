//package com.example.donkey.config;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
//
//
//@Configuration
//public class StaticResourceConfig implements WebFluxConfigurer {
//
//    @Value("${donkey.upload-root}")
//    private String uploadRoot;
//
//    @Override
//    public void addResourceHandlers(ResourceHandlerRegistry registry) {
//        // 把 http://localhost:8081/assets/** 映射到本地文件夹
//        registry.addResourceHandler("/assets/**")
//                .addResourceLocations("file:" + uploadRoot + "/");
//    }
//}
