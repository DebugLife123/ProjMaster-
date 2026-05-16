package com.spm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spm.dto.DashboardStats;
import com.spm.entity.*;
import com.spm.mapper.*;
import com.spm.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ProjectMapper projectMapper;
    private final TaskMapper taskMapper;
    private final DefectMapper defectMapper;
    private final RequirementMapper requirementMapper;
    private final ProjectMemberMapper memberMapper;
    private final ResourceWorkHourMapper workHourMapper;

    @Override
    public DashboardStats getStats(Long userId) {
        DashboardStats stats = new DashboardStats();

        // 项目统计
        List<Project> allProjects = projectMapper.selectList(null);
        stats.setTotalProjects(allProjects.size());
        stats.setInProgressProjects(
                allProjects.stream().filter(p -> p.getStatus() == 1).count());
        stats.setCompletedProjects(
                allProjects.stream().filter(p -> p.getStatus() == 3).count());

        // 项目状态图表
        Map<Integer, Long> statusCount = allProjects.stream()
                .collect(Collectors.groupingBy(Project::getStatus, Collectors.counting()));
        List<Map<String, Object>> projectChart = new ArrayList<>();
        statusCount.forEach((status, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("status", status);
            item.put("count", count);
            projectChart.add(item);
        });
        stats.setProjectStatusChart(projectChart);

        // 任务统计（所有任务）
        List<Task> allTasks = taskMapper.selectList(null);
        stats.setTotalTasks(allTasks.size());
        stats.setCompletedTasks(
                allTasks.stream().filter(t -> t.getStatus() == 2).count());
        stats.setOverdueTasks(
                allTasks.stream().filter(t -> t.getStatus() != 2 && t.getStatus() != 3 && t.getStatus() != 4
                        && t.getPlanEndDate() != null && t.getPlanEndDate().isBefore(LocalDate.now())).count());

        // 任务状态图表
        Map<Integer, Long> taskStatusCount = allTasks.stream()
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));
        List<Map<String, Object>> taskChart = new ArrayList<>();
        taskStatusCount.forEach((status, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("status", status);
            item.put("count", count);
            taskChart.add(item);
        });
        stats.setTaskStatusChart(taskChart);

        // 缺陷统计
        List<Defect> allDefects = defectMapper.selectList(null);
        stats.setOpenDefects(
                allDefects.stream().filter(d -> d.getStatus() >= 0 && d.getStatus() <= 3).count());
        stats.setResolvedDefects(
                allDefects.stream().filter(d -> d.getStatus() == 4).count());

        // 需求统计
        List<Requirement> allReqs = requirementMapper.selectList(null);
        stats.setPendingRequirements(
                allReqs.stream().filter(r -> r.getStatus() == 0).count());
        stats.setCompletedRequirements(
                allReqs.stream().filter(r -> r.getStatus() == 4).count());

        // 工作量数据（当前用户近期的工时记录）
        if (userId != null) {
            LambdaQueryWrapper<ResourceWorkHour> whWrapper = new LambdaQueryWrapper<>();
            whWrapper.eq(ResourceWorkHour::getUserId, userId);
            whWrapper.orderByDesc(ResourceWorkHour::getWorkDate);
            whWrapper.last("LIMIT 30");
            List<ResourceWorkHour> recentHours = workHourMapper.selectList(whWrapper);
            stats.setWorkloadData(recentHours);
        }

        return stats;
    }

    @Override
    public List<Map<String, Object>> getProjectTrend() {
        // 最近12个月的月度项目创建趋势
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (int i = 11; i >= 0; i--) {
            LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);

            LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(Project::getCreateTime, monthStart.atStartOfDay())
                    .le(Project::getCreateTime, monthEnd.atTime(23, 59, 59));

            long count = projectMapper.selectCount(wrapper);

            Map<String, Object> item = new HashMap<>();
            item.put("month", monthStart.toString().substring(0, 7));
            item.put("count", count);
            trend.add(item);
        }

        return trend;
    }

    @Override
    public List<Map<String, Object>> getDefectTrend(Integer days) {
        if (days == null || days <= 0) {
            days = 30;
        }
        // 最近N天的每日缺陷创建趋势
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = now.minusDays(i);

            LambdaQueryWrapper<Defect> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(Defect::getCreateTime, date.atStartOfDay())
                    .le(Defect::getCreateTime, date.atTime(23, 59, 59));

            long count = defectMapper.selectCount(wrapper);

            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("count", count);
            trend.add(item);
        }

        return trend;
    }
}
