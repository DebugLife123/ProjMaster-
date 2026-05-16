package com.spm.controller;

import com.spm.common.ApiResponse;
import com.spm.common.PageResult;
import com.spm.dto.DefectQuery;
import com.spm.entity.Defect;
import com.spm.security.JwtUserDetails;
import com.spm.service.DefectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/defects")
@RequiredArgsConstructor
@Tag(name = "Defect", description = "缺陷管理")
public class DefectController {

    private final DefectService defectService;

    @GetMapping
    @Operation(summary = "分页查询缺陷列表")
    public ApiResponse<PageResult<Defect>> list(DefectQuery query) {
        return ApiResponse.success(PageResult.of(defectService.listDefects(query)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取缺陷")
    public ApiResponse<Defect> getById(@PathVariable Long id) {
        return ApiResponse.success(defectService.getDefectById(id));
    }

    @PostMapping
    @Operation(summary = "创建缺陷")
    public ApiResponse<Void> create(@Valid @RequestBody Defect defect) {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        defect.setSubmitterId(user.getId());
        defectService.createDefect(defect);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新缺陷")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Defect defect) {
        defectService.updateDefect(id, defect);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除缺陷")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        defectService.deleteDefect(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新缺陷状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer newStatus = Integer.valueOf(params.get("status").toString());
        defectService.updateStatus(id, newStatus, params);
        return ApiResponse.success();
    }

    @GetMapping("/stats/{projectId}")
    @Operation(summary = "获取缺陷统计数据")
    public ApiResponse<List<Map<String, Object>>> getStats(@PathVariable Long projectId) {
        return ApiResponse.success(defectService.getDefectStats(projectId));
    }
}
