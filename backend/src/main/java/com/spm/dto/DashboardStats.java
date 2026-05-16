package com.spm.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardStats {
    // 项目统计
    private long totalProjects;
    private long inProgressProjects;
    private long completedProjects;
    // 任务统计
    private long totalTasks;
    private long completedTasks;
    private long overdueTasks;
    // 缺陷统计
    private long openDefects;
    private long resolvedDefects;
    // 需求统计
    private long pendingRequirements;
    private long completedRequirements;
    // 工作量
    private Object workloadData;
    // 图表
    private List<Map<String, Object>> projectStatusChart;
    private List<Map<String, Object>> taskStatusChart;
    private List<Map<String, Object>> defectTrendChart;
}
