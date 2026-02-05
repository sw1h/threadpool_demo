package com.demo.threadpool.controller;

import com.demo.threadpool.model.ApiResult;
import com.demo.threadpool.model.ReportTask;
import com.demo.threadpool.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.RejectedExecutionException;

/**
 * 报表生成控制器
 * 提供同步和异步两种接口来演示差异
 */
@Slf4j
@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * 【同步模式】生成报表
     * 问题演示：这个请求会阻塞直到报表生成完成
     * 如果处理时间超过HTTP超时时间，会导致请求失败
     * 
     * @param name    报表名称
     * @param seconds 模拟处理时间
     */
    @PostMapping("/sync")
    public ApiResult<ReportTask> generateSync(
            @RequestParam(defaultValue = "月度销售统计报表") String name,
            @RequestParam(defaultValue = "10") int seconds) {

        log.info("收到同步报表生成请求: {}, 处理时间: {}秒", name, seconds);

        // 限制最大处理时间，避免演示时等太久
        seconds = Math.min(seconds, 30);

        ReportTask task = reportService.generateReportSync(name, seconds);
        return ApiResult.success("报表生成完成", task);
    }

    /**
     * 【异步模式】提交报表生成任务
     * 优化后：立即返回任务ID，不阻塞请求
     * 
     * @param name    报表名称
     * @param seconds 模拟处理时间
     */
    @PostMapping("/async")
    public ApiResult<ReportTask> submitAsync(
            @RequestParam(defaultValue = "月度销售统计报表") String name,
            @RequestParam(defaultValue = "10") int seconds) {

        log.info("收到异步报表生成请求: {}, 处理时间: {}秒", name, seconds);

        // 限制最大处理时间
        seconds = Math.min(seconds, 60);

        try {
            ReportTask task = reportService.submitReportAsync(name, seconds);
            return ApiResult.success("任务已提交，请通过任务ID查询进度", task);
        } catch (RejectedExecutionException e) {
            log.warn("任务提交被拒绝: {}", e.getMessage());
            return ApiResult.error(503, "服务繁忙，请稍后重试。当前任务队列已满。");
        }
    }

    /**
     * 查询任务状态
     * 前端定时调用此接口获取任务进度
     */
    @GetMapping("/status/{taskId}")
    public ApiResult<ReportTask> getTaskStatus(@PathVariable String taskId) {
        ReportTask task = reportService.getTaskStatus(taskId);
        if (task == null) {
            return ApiResult.error(404, "任务不存在: " + taskId);
        }
        return ApiResult.success(task);
    }

    /**
     * 获取所有任务列表
     */
    @GetMapping("/tasks")
    public ApiResult<Map<String, ReportTask>> getAllTasks() {
        return ApiResult.success(reportService.getAllTasks());
    }

    /**
     * 清空任务列表
     */
    @DeleteMapping("/tasks")
    public ApiResult<Void> clearTasks() {
        reportService.clearTasks();
        return ApiResult.success("任务列表已清空", null);
    }

    /**
     * 获取线程池状态
     * 用于监控线程池运行情况
     */
    @GetMapping("/pool-status")
    public ApiResult<Map<String, Object>> getPoolStatus() {
        return ApiResult.success(reportService.getThreadPoolStatus());
    }
}
