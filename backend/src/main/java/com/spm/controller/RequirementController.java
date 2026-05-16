package com.spm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.common.ApiResponse;
import com.spm.common.PageResult;
import com.spm.dto.RequirementQuery;
import com.spm.entity.Requirement;
import com.spm.entity.RequirementChange;
import com.spm.service.RequirementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requirements")
@RequiredArgsConstructor
@Tag(name = "Requirement", description = "需求管理")
public class RequirementController {

    private final RequirementService requirementService;

    @GetMapping
    @Operation(summary = "分页查询需求列表")
    public ApiResponse<PageResult<Requirement>> list(RequirementQuery query) {
        IPage<Requirement> page = requirementService.listRequirements(query);
        return ApiResponse.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取需求")
    public ApiResponse<Requirement> getById(@PathVariable Long id) {
        Requirement requirement = requirementService.getRequirementById(id);
        return ApiResponse.success(requirement);
    }

    @PostMapping
    @Operation(summary = "创建需求")
    public ApiResponse<Void> create(@Valid @RequestBody Requirement requirement) {
        requirementService.createRequirement(requirement);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新需求")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Requirement requirement) {
        requirementService.updateRequirement(id, requirement);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除需求")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requirementService.deleteRequirement(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/review")
    @Operation(summary = "评审需求")
    public ApiResponse<Void> review(@PathVariable Long id,
                                     @RequestParam Integer result,
                                     @RequestParam String comment) {
        requirementService.reviewRequirement(id, result, comment);
        return ApiResponse.success();
    }

    @GetMapping("/{id}/changes")
    @Operation(summary = "获取需求变更历史")
    public ApiResponse<List<RequirementChange>> getChanges(@PathVariable Long id) {
        List<RequirementChange> changes = requirementService.getChanges(id);
        return ApiResponse.success(changes);
    }

    @GetMapping("/stats/{projectId}")
    @Operation(summary = "获取需求统计数据")
    public ApiResponse<List<Map<String, Object>>> getStats(@PathVariable Long projectId) {
        List<Map<String, Object>> stats = requirementService.getRequirementStats(projectId);
        return ApiResponse.success(stats);
    }
}
