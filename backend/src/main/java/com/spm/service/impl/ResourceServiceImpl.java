package com.spm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spm.common.BusinessException;
import com.spm.entity.Project;
import com.spm.entity.FileRecord;
import com.spm.entity.ProjectBudget;
import com.spm.entity.ResourceWorkHour;
import com.spm.entity.SysUser;
import com.spm.entity.Task;
import com.spm.mapper.FileRecordMapper;
import com.spm.mapper.ProjectBudgetMapper;
import com.spm.mapper.ProjectMapper;
import com.spm.mapper.ResourceWorkHourMapper;
import com.spm.mapper.SysUserMapper;
import com.spm.mapper.TaskMapper;
import com.spm.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {

    private final ResourceWorkHourMapper workHourMapper;
    private final ProjectBudgetMapper budgetMapper;
    private final FileRecordMapper fileRecordMapper;
    private final SysUserMapper sysUserMapper;
    private final TaskMapper taskMapper;
    private final ProjectMapper projectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logWorkHour(ResourceWorkHour workHour) {
        if (workHour.getProjectId() == null) {
            throw new BusinessException("project id is required");
        }
        if (workHour.getUserId() == null) {
            throw new BusinessException("user id is required");
        }
        if (workHour.getWorkHours() == null || workHour.getWorkHours().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("work hours must be greater than 0");
        }
        workHourMapper.insert(workHour);

        // 立即重新计算并持久化任务进度
        if (workHour.getTaskId() != null) {
            recalculateTaskProgress(workHour.getTaskId());
        }
    }

    /**
     * 根据所有记录的工时重新计算任务进度并持久化到数据库。
     */
    private void recalculateTaskProgress(Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) return;

        BigDecimal estimated = task.getEstimatedHours();
        if (estimated == null || estimated.compareTo(BigDecimal.ZERO) <= 0) return;

        List<Map<String, Object>> sums = workHourMapper.selectSumByTaskIds(List.of(taskId));
        BigDecimal logged = BigDecimal.ZERO;
        if (!sums.isEmpty()) {
            logged = (BigDecimal) sums.get(0).get("totalHours");
        }

        int pct = logged.multiply(BigDecimal.valueOf(100))
                .divide(estimated, 0, RoundingMode.HALF_UP).intValue();
        pct = Math.min(pct, 100);

        Task update = new Task();
        update.setId(taskId);
        update.setProgress(pct);
        if (pct >= 100) {
            update.setStatus(2);
            update.setActualEndDate(LocalDate.now());
        } else if (pct > 0 && task.getStatus() != null && task.getStatus() == 0) {
            update.setStatus(1);
            update.setActualStartDate(LocalDate.now());
        }
        taskMapper.updateById(update);
    }

    @Override
    public List<Map<String, Object>> getWorkHours(Long projectId, Long userId) {
        return workHourMapper.selectWorkHourList(projectId, userId);
    }

    @Override
    public List<Map<String, Object>> getMonthlyReport(Long projectId, Integer year) {
        if (year == null) {
            year = Calendar.getInstance().get(Calendar.YEAR);
        }
        return workHourMapper.selectMonthlyReport(projectId, year, null, null);
    }

    @Override
    public List<Map<String, Object>> getMemberLoad(Long projectId) {
        // 查询项目获取其日期范围
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("project not found");
        }

        // 根据项目工期计算预期总工时
        int expectedHours = calcProjectExpectedHours(project.getStartDate(), project.getEndDate());

        // 汇总每个成员的工时
        LambdaQueryWrapper<ResourceWorkHour> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceWorkHour::getProjectId, projectId);
        List<ResourceWorkHour> allHours = workHourMapper.selectList(wrapper);

        Map<Long, Map<String, Object>> loadMap = new LinkedHashMap<>();
        for (ResourceWorkHour wh : allHours) {
            loadMap.computeIfAbsent(wh.getUserId(), k -> {
                Map<String, Object> m = new HashMap<>();
                m.put("userId", k);
                m.put("workHours", BigDecimal.ZERO);
                m.put("expectedHours", expectedHours);
                // 查询用户姓名
                SysUser user = sysUserMapper.selectById(k);
                m.put("userName", user != null ? user.getRealName() : ("User-" + k));
                return m;
            });
            Map<String, Object> entry = loadMap.get(wh.getUserId());
            entry.put("workHours",
                    ((BigDecimal) entry.get("workHours")).add(wh.getWorkHours()));
        }
        return new ArrayList<>(loadMap.values());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setBudget(ProjectBudget budget) {
        if (budget.getProjectId() == null) {
            throw new BusinessException("project id is required");
        }
        if (budget.getPlannedAmount() == null) {
            budget.setPlannedAmount(BigDecimal.ZERO);
        }
        if (budget.getActualAmount() == null) {
            budget.setActualAmount(BigDecimal.ZERO);
        }
        budgetMapper.insert(budget);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBudget(Long id, ProjectBudget budget) {
        ProjectBudget existing = budgetMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("budget record not found");
        }
        budget.setId(id);
        budgetMapper.updateById(budget);
    }

    @Override
    public List<ProjectBudget> getBudgets(Long projectId) {
        LambdaQueryWrapper<ProjectBudget> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectBudget::getProjectId, projectId);
        List<ProjectBudget> budgets = budgetMapper.selectList(wrapper);
        for (ProjectBudget b : budgets) {
            if (b.getApprovalFileId() != null) {
                FileRecord file = fileRecordMapper.selectById(b.getApprovalFileId());
                if (file != null) {
                    b.setApprovalFileName(file.getOriginalName());
                }
            }
        }
        return budgets;
    }

    @Override
    public Map<String, Object> getBudgetSummary(Long projectId) {
        List<ProjectBudget> budgets = getBudgets(projectId);

        BigDecimal totalPlanned = BigDecimal.ZERO;
        BigDecimal totalActual = BigDecimal.ZERO;

        for (ProjectBudget b : budgets) {
            totalPlanned = totalPlanned.add(b.getPlannedAmount() != null ? b.getPlannedAmount() : BigDecimal.ZERO);
            totalActual = totalActual.add(b.getActualAmount() != null ? b.getActualAmount() : BigDecimal.ZERO);
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalPlanned", totalPlanned);
        summary.put("totalActual", totalActual);
        summary.put("variance", totalPlanned.subtract(totalActual));
        summary.put("budgetCount", budgets.size());

        // 预算使用率
        if (totalPlanned.compareTo(BigDecimal.ZERO) > 0) {
            double utilization = totalActual.divide(totalPlanned, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
            summary.put("utilizationRate", String.format("%.2f%%", utilization));
        } else {
            summary.put("utilizationRate", "0.00%");
        }

        return summary;
    }

    /**
     * 根据当月工作日 × 8小时/天计算月度预期工时。
     */
    private int calcMonthlyExpectedHours() {
        LocalDate now = LocalDate.now();
        LocalDate firstDay = now.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate lastDay = now.with(TemporalAdjusters.lastDayOfMonth());
        int weekdays = 0;
        LocalDate d = firstDay;
        while (!d.isAfter(lastDay)) {
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) {
                weekdays++;
            }
            d = d.plusDays(1);
        }
        return weekdays * 8;
    }

    /**
     * 根据项目工期计算预期工时（工作日 × 8小时/天）。
     */
    private int calcProjectExpectedHours(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        int weekdays = 0;
        LocalDate d = startDate;
        while (!d.isAfter(endDate)) {
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) {
                weekdays++;
            }
            d = d.plusDays(1);
        }
        return weekdays * 8;
    }
}
