package com.demo.threadpool.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 线程池配置类
 * 包含自定义的线程池和拒绝策略
 */
@Slf4j
@Configuration
public class ThreadPoolConfig {

    /**
     * 报表生成专用线程池
     * 配置说明：
     * - 核心线程数：2（模拟资源受限场景）
     * - 最大线程数：4
     * - 队列容量：3（故意设小，便于演示拒绝策略）
     * - 线程存活时间：60秒
     */
    @Bean("reportExecutor")
    public ThreadPoolExecutor reportExecutor() {
        return new ThreadPoolExecutor(
                2, // 核心线程数
                4, // 最大线程数
                60, // 线程空闲存活时间
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(3), // 有界队列，容量为3
                new ReportThreadFactory(), // 自定义线程工厂
                new ReportRejectedHandler() // 自定义拒绝策略
        );
    }

    /**
     * 自定义线程工厂
     * 为线程设置有意义的名称，便于问题排查
     */
    static class ReportThreadFactory implements ThreadFactory {
        private final AtomicInteger threadNumber = new AtomicInteger(1);
        private final String namePrefix = "report-worker-";

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, namePrefix + threadNumber.getAndIncrement());
            t.setDaemon(false);
            if (t.getPriority() != Thread.NORM_PRIORITY) {
                t.setPriority(Thread.NORM_PRIORITY);
            }
            log.info("创建新的报表处理线程: {}", t.getName());
            return t;
        }
    }

    /**
     * 自定义拒绝策略
     * 当线程池和队列都满时的处理方式：
     * 1. 记录日志告警
     * 2. 将任务信息保存到数据库（模拟）
     * 3. 返回友好提示而不是直接抛异常
     */
    public static class ReportRejectedHandler implements RejectedExecutionHandler {

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
            // 获取线程池状态信息
            int poolSize = executor.getPoolSize();
            int activeCount = executor.getActiveCount();
            int queueSize = executor.getQueue().size();
            long completedTaskCount = executor.getCompletedTaskCount();

            log.warn("============== 任务被拒绝 ==============");
            log.warn("线程池状态: 池大小={}, 活跃线程={}, 队列大小={}, 已完成任务={}",
                    poolSize, activeCount, queueSize, completedTaskCount);
            log.warn("拒绝原因: 线程池已满载，无法接受新任务");
            log.warn("处理策略: 任务信息将被记录，稍后重试或人工处理");
            log.warn("=========================================");

            // 这里可以将被拒绝的任务保存到数据库、消息队列等
            // 实际项目中可以实现任务持久化和重试机制

            // 抛出自定义异常，让调用方知道任务被拒绝
            throw new RejectedExecutionException("报表生成服务繁忙，请稍后重试");
        }
    }
}
