package com.spm.controller;

import com.spm.common.ApiResponse;
import com.spm.dto.DashboardStats;
import com.spm.security.JwtUserDetails;
import com.spm.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "仪表盘管理")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @Operation(summary = "获取仪表盘统计数据")
    public ApiResponse<DashboardStats> getStats() {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        DashboardStats stats = dashboardService.getStats(user.getId());
        return ApiResponse.success(stats);
    }

    @GetMapping("/project-trend")
    @Operation(summary = "获取项目趋势数据")
    public ApiResponse<List<Map<String, Object>>> getProjectTrend() {
        List<Map<String, Object>> trend = dashboardService.getProjectTrend();
        return ApiResponse.success(trend);
    }

    @GetMapping("/defect-trend")
    @Operation(summary = "获取缺陷趋势数据")
    public ApiResponse<List<Map<String, Object>>> getDefectTrend(@RequestParam(required = false, defaultValue = "30") Integer days) {
        List<Map<String, Object>> trend = dashboardService.getDefectTrend(days);
        return ApiResponse.success(trend);
    }
}
