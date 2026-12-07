package com.goflash.api;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.goflash.api.mapper")
public class GoFlashApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoFlashApiApplication.class, args);
    }
}
