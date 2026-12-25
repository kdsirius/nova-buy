package com.sirius.mall;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 商城交易服务启动入口（包根 com.sirius.mall，与公共 Starter 包 com.sirius.common 严格隔离）。
 */
@EnableScheduling
@SpringBootApplication
public class MallApplication {
    public static void main(String[] args) {
        SpringApplication.run(MallApplication.class, args);
    }
}
