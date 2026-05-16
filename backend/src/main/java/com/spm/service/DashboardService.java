package com.spm.service;

import com.spm.dto.DashboardStats;

import java.util.List;
import java.util.Map;

public interface DashboardService {

    DashboardStats getStats(Long userId);

    List<Map<String, Object>> getProjectTrend();

    List<Map<String, Object>> getDefectTrend(Integer days);
}
