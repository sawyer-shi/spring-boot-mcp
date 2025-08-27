package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Spring Boot MCP Application Main Class / Spring Boot MCP 应用主启动类
 * 
 * This is the main entry point for the Spring Boot application.
 * 这是Spring Boot应用程序的主要入口点。
 * 
 * Features included / 包含的功能:
 * - Product Management / 商品管理
 * - Customer Management / 客户管理  
 * - Order Management / 订单管理
 * - Transaction Reports / 交易报表
 * - H2 In-Memory Database / H2内存数据库
 * - Caching Support / 缓存支持
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching  // Enable caching support / 启用缓存支持
@EnableTransactionManagement  // Enable transaction management / 启用事务管理
public class SpringBootMcpApplication {

    /**
     * Main method to start the Spring Boot application / 启动Spring Boot应用程序的主方法
     * 
     * @param args command line arguments / 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringBootMcpApplication.class, args);
        System.out.println("===========================================");
        System.out.println("Spring Boot MCP Application Started Successfully!");
        System.out.println("Application is running on port: 8088");
        System.out.println("H2 Console: http://localhost:8088/h2-console");
        System.out.println("===========================================");
    }
}
