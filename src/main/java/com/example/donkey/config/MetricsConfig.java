package com.example.donkey.config;


import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    public MetricsConfig(MeterRegistry registry) {
        // 这里可以统一打标签，例如实例名
        registry.config().commonTags("app", "donkey-behavior-platform");
    }
}
