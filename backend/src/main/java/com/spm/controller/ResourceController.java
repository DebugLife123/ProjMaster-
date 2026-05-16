package com.spm.controller;

import com.spm.common.ApiResponse;
import com.spm.entity.ProjectBudget;
import com.spm.entity.ResourceWorkHour;
import com.spm.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
@Tag(name = "Resource", description = "资源管理")
public class ResourceController {

    private final ResourceService resourceService;

    @PostMapping("/work-hour")
    @Operation(summary = "记录工时")
    public ApiResponse<Void> logWorkHour(@Valid @RequestBody ResourceWorkHour workHour) {
        resourceService.logWorkHour(workHour);
        return ApiResponse.success();
    }

    @GetMapping("/work-hours")
    @Operation(summary = "获取工时记录")
    public ApiResponse<List<Map<String, Object>>> getWorkHours(@RequestParam Long projectId,
                                                                @RequestParam(required = false) Long userId) {
        List<Map<String, Object>> list = resourceService.getWorkHours(projectId, userId);
        return ApiResponse.success(list);
    }

    @GetMapping("/monthly-report")
    @Operation(summary = "获取月度工时报告")
    public ApiResponse<List<Map<String, Object>>> getMonthlyReport(@RequestParam Long projectId,
                                                                    @RequestParam(required = false) Integer year) {
        List<Map<String, Object>> report = resourceService.getMonthlyReport(projectId, year);
        return ApiResponse.success(report);
    }

    @GetMapping("/member-load/{projectId}")
    @Operation(summary = "获取成员工作量")
    public ApiResponse<List<Map<String, Object>>> getMemberLoad(@PathVariable Long projectId) {
        List<Map<String, Object>> load = resourceService.getMemberLoad(projectId);
        return ApiResponse.success(load);
    }

    @PostMapping("/budget")
    @Operation(summary = "设置预算")
    public ApiResponse<Void> setBudget(@Valid @RequestBody ProjectBudget budget) {
        resourceService.setBudget(budget);
        return ApiResponse.success();
    }

    @PutMapping("/budget/{id}")
    @Operation(summary = "更新预算")
    public ApiResponse<Void> updateBudget(@PathVariable Long id, @RequestBody ProjectBudget budget) {
        resourceService.updateBudget(id, budget);
        return ApiResponse.success();
    }

    @GetMapping("/budgets/{projectId}")
    @Operation(summary = "获取项目预算")
    public ApiResponse<List<ProjectBudget>> getBudgets(@PathVariable Long projectId) {
        List<ProjectBudget> budgets = resourceService.getBudgets(projectId);
        return ApiResponse.success(budgets);
    }

    @GetMapping("/budget-summary/{projectId}")
    @Operation(summary = "获取预算汇总")
    public ApiResponse<Map<String, Object>> getBudgetSummary(@PathVariable Long projectId) {
        Map<String, Object> summary = resourceService.getBudgetSummary(projectId);
        return ApiResponse.success(summary);
    }
}
