package com.spm.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spm.common.BusinessException;
import com.spm.dto.TaskQuery;
import com.spm.entity.Project;
import com.spm.entity.Task;
import com.spm.entity.SysUser;
import com.spm.mapper.ProjectMapper;
import com.spm.mapper.ResourceWorkHourMapper;
import com.spm.mapper.TaskMapper;
import com.spm.mapper.SysUserMapper;
import com.spm.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;
    private final ResourceWorkHourMapper workHourMapper;
    private final ProjectMapper projectMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public IPage<Task> listTasks(TaskQuery query) {
        Page<Task> pageParam = new Page<>(query.getPage(), query.getPageSize());
        IPage<Task> page = taskMapper.selectPageWithUser(
                pageParam, query.getProjectId(), query.getStatus(),
                query.getAssigneeId(), query.getPriority(), query.getKeyword());
        fillProgressFromWorkHours(page.getRecords());
        return page;
    }

    @Override
    public Task getTaskById(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("task not found");
        }
        // 填充项目名称
        if (task.getProjectId() != null) {
            Project project = projectMapper.selectById(task.getProjectId());
            if (project != null) {
                task.setProjectName(project.getProjectName());
            }
        }
        // 填充负责人姓名
        if (task.getAssigneeId() != null) {
            SysUser assignee = sysUserMapper.selectById(task.getAssigneeId());
            if (assignee != null) {
                task.setAssigneeName(assignee.getRealName());
            }
        }
        // 填充报告人姓名
        if (task.getReporterId() != null) {
            SysUser reporter = sysUserMapper.selectById(task.getReporterId());
            if (reporter != null) {
                task.setReporterName(reporter.getRealName());
            }
        }
        fillProgressFromWorkHours(Collections.singletonList(task));
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createTask(Task task) {
        task.setTaskCode(generateTaskCode(task.getProjectId()));
        if (task.getStatus() == null) {
            task.setStatus(0);
        }
        task.setProgress(task.getProgress() != null ? task.getProgress() : 0);
        taskMapper.insert(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTask(Long id, Task task) {
        Task existing = taskMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("task not found");
        }
        task.setId(id);
        taskMapper.updateById(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long id) {
        Task existing = taskMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("task not found");
        }

        // 检查是否存在子任务
        LambdaQueryWrapper<Task> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(Task::getParentId, id);
        if (taskMapper.selectCount(childWrapper) > 0) {
            throw new BusinessException("task has child tasks, cannot delete");
        }

        taskMapper.deleteById(id);
    }

    @Override
    public List<Task> getProjectTasks(Long projectId) {
        List<Task> tasks = taskMapper.selectByProjectId(projectId);
        fillProgressFromWorkHours(tasks);
        return tasks;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(Long id, Integer progress) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("task not found");
        }
        if (progress < 0 || progress > 100) {
            throw new BusinessException("progress must be between 0 and 100");
        }
        task.setProgress(progress);

        // 根据进度自动更新状态
        if (progress == 100) {
            task.setStatus(2);
            task.setActualEndDate(LocalDate.now());
        } else if (progress > 0 && task.getStatus() == 0) {
            task.setStatus(1);
            task.setActualStartDate(LocalDate.now());
        }

        taskMapper.updateById(task);
    }

    @Override
    public List<Task> getOverdueTasks(Long projectId) {
        return taskMapper.selectOverdueTasks(projectId, null);
    }

    @Override
    public List<Map<String, Object>> getTaskStats(Long projectId) {
        return taskMapper.selectTaskStats(projectId);
    }

    @Override
    public List<Task> getChildTasks(Long parentId) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getParentId, parentId)
                .orderByAsc(Task::getSort);
        return taskMapper.selectList(wrapper);
    }

    /**
     * 根据实际工时 / 预估工时计算任务进度。
     * 在获取任务后调用，确保进度始终是最新的。
     */
    private void fillProgressFromWorkHours(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) return;

        List<Long> taskIds = tasks.stream().map(Task::getId).collect(Collectors.toList());
        List<Map<String, Object>> sums = workHourMapper.selectSumByTaskIds(taskIds);
        Map<Long, BigDecimal> hoursMap = new HashMap<>();
        for (Map<String, Object> row : sums) {
            Long tid = ((Number) row.get("taskId")).longValue();
            BigDecimal total = (BigDecimal) row.get("totalHours");
            hoursMap.put(tid, total);
        }

        for (Task task : tasks) {
            BigDecimal estimated = task.getEstimatedHours();
            if (estimated != null && estimated.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal logged = hoursMap.getOrDefault(task.getId(), BigDecimal.ZERO);
                int pct = logged.multiply(BigDecimal.valueOf(100))
                        .divide(estimated, 0, RoundingMode.HALF_UP).intValue();
                pct = Math.min(pct, 100);
                task.setProgress(pct);

                // 当进度达到100%时自动设置状态为已完成
                if (pct >= 100 && !Integer.valueOf(2).equals(task.getStatus())) {
                    task.setStatus(2);
                    task.setActualEndDate(LocalDate.now());
                    // 将状态变更持久化到数据库
                    Task update = new Task();
                    update.setId(task.getId());
                    update.setStatus(2);
                    update.setActualEndDate(LocalDate.now());
                    taskMapper.updateById(update);
                }
            } else {
                task.setProgress(task.getProgress() != null ? task.getProgress() : 0);
            }
        }
    }

    /**
     * 生成任务编号，如 TASK-20260514-0001。
     */
    private String generateTaskCode(Long projectId) {
        String datePrefix = "TASK-" + DateUtil.format(DateUtil.date(LocalDate.now()), DatePattern.PURE_DATE_FORMAT);
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Task::getTaskCode, datePrefix);
        wrapper.orderByDesc(Task::getId);
        wrapper.last("LIMIT 1");
        List<Task> last = taskMapper.selectList(wrapper);
        int seq = 1;
        if (!last.isEmpty()) {
            String code = last.get(0).getTaskCode();
            seq = Integer.parseInt(code.substring(code.length() - 4)) + 1;
        }
        return datePrefix + "-" + String.format("%04d", seq);
    }
}
