package com.demo.threadpool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 报表生成服务异步化改造Demo
 * 演示同步模式下的页面假死问题以及异步模式的优化方案
 */
@SpringBootApplication
public class ThreadPoolDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ThreadPoolDemoApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  报表生成服务异步化改造Demo已启动!");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("========================================\n");
    }
}
