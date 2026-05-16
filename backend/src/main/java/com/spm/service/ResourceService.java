package com.spm.service;

import com.spm.entity.ProjectBudget;
import com.spm.entity.ResourceWorkHour;

import java.util.List;
import java.util.Map;

public interface ResourceService {

    void logWorkHour(ResourceWorkHour workHour);

    List<Map<String, Object>> getWorkHours(Long projectId, Long userId);

    List<Map<String, Object>> getMonthlyReport(Long projectId, Integer year);

    List<Map<String, Object>> getMemberLoad(Long projectId);

    void setBudget(ProjectBudget budget);

    void updateBudget(Long id, ProjectBudget budget);

    List<ProjectBudget> getBudgets(Long projectId);

    Map<String, Object> getBudgetSummary(Long projectId);
}
