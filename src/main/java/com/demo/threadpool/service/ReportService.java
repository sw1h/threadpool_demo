package com.demo.threadpool.service;

import com.demo.threadpool.model.ReportTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

/**
 * 报表生成服务
 * 提供同步和异步两种模式来演示性能差异
 */
@Slf4j
@Service
public class ReportService {

    private final ThreadPoolExecutor reportExecutor;

    /**
     * 任务存储（实际项目中应该使用Redis或数据库）
     */
    private final Map<String, ReportTask> taskStorage = new ConcurrentHashMap<>();

    public ReportService(@Qualifier("reportExecutor") ThreadPoolExecutor reportExecutor) {
        this.reportExecutor = reportExecutor;
    }

    /**
     * 【同步模式】生成报表
     * 问题：直接阻塞HTTP线程，导致：
     * 1. 页面假死，用户无法操作
     * 2. HTTP请求可能超时
     * 3. 占用Web容器线程资源
     * 
     * @param reportName 报表名称
     * @param seconds    模拟处理时间（秒）
     * @return 生成的报表任务信息
     */
    public ReportTask generateReportSync(String reportName, int seconds) {
        String taskId = UUID.randomUUID().toString().substring(0, 8);
        ReportTask task = new ReportTask(taskId, reportName, seconds);

        log.info("[同步模式] 开始生成报表: {}, 预计耗时: {}秒", reportName, seconds);
        task.setStatus("RUNNING");

        try {
            // 模拟复杂的统计计算过程
            for (int i = 1; i <= seconds; i++) {
                Thread.sleep(1000);
                int progress = (i * 100) / seconds;
                task.setProgress(progress);
                log.info("[同步模式] 报表{} 处理进度: {}%", reportName, progress);
            }

            task.setStatus("COMPLETED");
            task.setProgress(100);
            task.setCompleteTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            task.setMessage("报表生成成功！包含统计数据若干条。");
            log.info("[同步模式] 报表生成完成: {}", reportName);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            task.setStatus("FAILED");
            task.setMessage("报表生成被中断");
            log.error("[同步模式] 报表生成被中断: {}", reportName);
        }

        return task;
    }

    /**
     * 【异步模式】提交报表生成任务
     * 优化点：
     * 1. 立即返回任务ID，不阻塞HTTP请求
     * 2. 任务在后台线程池中执行
     * 3. 前端可以轮询查询任务进度
     * 4. 自定义拒绝策略处理过载情况
     * 
     * @param reportName 报表名称
     * @param seconds    模拟处理时间（秒）
     * @return 任务ID
     */
    public ReportTask submitReportAsync(String reportName, int seconds) {
        String taskId = UUID.randomUUID().toString().substring(0, 8);
        ReportTask task = new ReportTask(taskId, reportName, seconds);
        task.setStatus("PENDING");

        // 先保存任务
        taskStorage.put(taskId, task);

        log.info("[异步模式] 提交报表任务: {}, taskId={}, 预计耗时: {}秒", reportName, taskId, seconds);

        // 提交到线程池异步执行
        reportExecutor.submit(() -> {
            try {
                task.setStatus("RUNNING");
                log.info("[异步模式] 开始处理任务: {}, 线程: {}", taskId, Thread.currentThread().getName());

                // 模拟复杂的统计计算过程
                for (int i = 1; i <= seconds; i++) {
                    Thread.sleep(1000);
                    int progress = (i * 100) / seconds;
                    task.setProgress(progress);
                    log.info("[异步模式] 任务{} 进度: {}%", taskId, progress);
                }

                task.setStatus("COMPLETED");
                task.setProgress(100);
                task.setCompleteTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                task.setMessage("报表生成成功！包含统计数据若干条。");
                log.info("[异步模式] 任务完成: {}", taskId);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                task.setStatus("FAILED");
                task.setMessage("任务被中断");
                log.error("[异步模式] 任务被中断: {}", taskId);
            } catch (Exception e) {
                task.setStatus("FAILED");
                task.setMessage("任务执行异常: " + e.getMessage());
                log.error("[异步模式] 任务异常: {}", taskId, e);
            }
        });

        return task;
    }

    /**
     * 查询任务状态
     */
    public ReportTask getTaskStatus(String taskId) {
        return taskStorage.get(taskId);
    }

    /**
     * 获取所有任务
     */
    public Map<String, ReportTask> getAllTasks() {
        return taskStorage;
    }

    /**
     * 清空任务列表
     */
    public void clearTasks() {
        taskStorage.clear();
        log.info("任务列表已清空");
    }

    /**
     * 获取线程池状态
     */
    public Map<String, Object> getThreadPoolStatus() {
        Map<String, Object> status = new ConcurrentHashMap<>();
        status.put("corePoolSize", reportExecutor.getCorePoolSize());
        status.put("maximumPoolSize", reportExecutor.getMaximumPoolSize());
        status.put("poolSize", reportExecutor.getPoolSize());
        status.put("activeCount", reportExecutor.getActiveCount());
        status.put("queueSize", reportExecutor.getQueue().size());
        status.put("queueRemainingCapacity", reportExecutor.getQueue().remainingCapacity());
        status.put("completedTaskCount", reportExecutor.getCompletedTaskCount());
        status.put("taskCount", reportExecutor.getTaskCount());
        return status;
    }
}
