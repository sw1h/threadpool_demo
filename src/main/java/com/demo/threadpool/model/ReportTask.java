package com.demo.threadpool.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 报表任务实体
 */
@Data
public class ReportTask {

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 报表名称
     */
    private String reportName;

    /**
     * 任务状态: PENDING-待处理, RUNNING-处理中, COMPLETED-已完成, FAILED-失败
     */
    private String status;

    /**
     * 进度百分比 (0-100)
     */
    private int progress;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 完成时间
     */
    private String completeTime;

    /**
     * 结果消息
     */
    private String message;

    /**
     * 模拟的处理时长(秒)
     */
    private int processingSeconds;

    public ReportTask() {
        this.createTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.status = "PENDING";
        this.progress = 0;
    }

    public ReportTask(String taskId, String reportName, int processingSeconds) {
        this();
        this.taskId = taskId;
        this.reportName = reportName;
        this.processingSeconds = processingSeconds;
    }
}
