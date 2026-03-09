package com.example.donkey;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.example.donkey.mapper")
public class DonkeyBehaviorPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(DonkeyBehaviorPlatformApplication.class, args);
    }
}
