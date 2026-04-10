package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 电子商城系统启动类
 */
@SpringBootApplication
@EnableAsync
public class EcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
        System.out.println("========================================");
        System.out.println("电子商城系统启动成功！");
        System.out.println("访问地址: http://localhost:8080/api");
        System.out.println("Swagger文档: http://localhost:8080/api/swagger-ui/");
        System.out.println("========================================");
    }
}
