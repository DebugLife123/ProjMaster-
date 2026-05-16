package com.spm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.common.ApiResponse;
import com.spm.common.PageResult;
import com.spm.dto.ProjectQuery;
import com.spm.entity.Project;
import com.spm.entity.ProjectMember;
import com.spm.entity.ProjectMilestone;
import com.spm.security.JwtUserDetails;
import com.spm.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Project", description = "项目管理")
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    @Operation(summary = "分页查询项目列表")
    public ApiResponse<PageResult<Project>> list(ProjectQuery query) {
        IPage<Project> page = projectService.listProjects(query);
        return ApiResponse.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取项目")
    public ApiResponse<Project> getById(@PathVariable Long id) {
        Project project = projectService.getProjectById(id);
        return ApiResponse.success(project);
    }

    @GetMapping("/my")
    @Operation(summary = "获取当前用户的项目")
    public ApiResponse<List<Project>> getMyProjects() {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<Project> projects = projectService.listByUserId(user.getId());
        return ApiResponse.success(projects);
    }

    @PostMapping
    @Operation(summary = "创建项目")
    public ApiResponse<Void> create(@Valid @RequestBody Project project) {
        projectService.createProject(project);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新项目")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Project project) {
        projectService.updateProject(id, project);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除项目")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/archive")
    @Operation(summary = "归档项目")
    public ApiResponse<Void> archive(@PathVariable Long id) {
        projectService.archiveProject(id);
        return ApiResponse.success();
    }

    @GetMapping("/{id}/members")
    @Operation(summary = "获取项目成员")
    public ApiResponse<List<ProjectMember>> getMembers(@PathVariable Long id) {
        List<ProjectMember> members = projectService.getMembers(id);
        return ApiResponse.success(members);
    }

    @GetMapping("/{id}/member-users")
    @Operation(summary = "获取项目成员用户列表（下拉框）")
    public ApiResponse<List<Map<String, Object>>> getMemberUsers(@PathVariable Long id) {
        List<ProjectMember> members = projectService.getMembers(id);
        List<Map<String, Object>> users = members.stream().map(m -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", m.getUserId());
            map.put("realName", m.getUserName());
            return map;
        }).collect(Collectors.toList());
        return ApiResponse.success(users);
    }

    @PostMapping("/members")
    @Operation(summary = "添加项目成员")
    public ApiResponse<Void> addMember(@RequestBody ProjectMember member) {
        projectService.addMember(member);
        return ApiResponse.success();
    }

    @DeleteMapping("/members/{id}")
    @Operation(summary = "移除项目成员")
    public ApiResponse<Void> removeMember(@PathVariable Long id) {
        projectService.removeMember(id);
        return ApiResponse.success();
    }

    @GetMapping("/{id}/milestones")
    @Operation(summary = "获取项目里程碑")
    public ApiResponse<List<ProjectMilestone>> getMilestones(@PathVariable Long id) {
        List<ProjectMilestone> milestones = projectService.getMilestones(id);
        return ApiResponse.success(milestones);
    }

    @PostMapping("/milestones")
    @Operation(summary = "添加项目里程碑")
    public ApiResponse<Void> addMilestone(@RequestBody ProjectMilestone milestone) {
        projectService.addMilestone(milestone);
        return ApiResponse.success();
    }

    @PutMapping("/milestones/{id}")
    @Operation(summary = "更新里程碑")
    public ApiResponse<Void> updateMilestone(@PathVariable Long id, @RequestBody ProjectMilestone milestone) {
        projectService.updateMilestone(id, milestone);
        return ApiResponse.success();
    }

    @DeleteMapping("/milestones/{id}")
    @Operation(summary = "删除里程碑")
    public ApiResponse<Void> deleteMilestone(@PathVariable Long id) {
        projectService.deleteMilestone(id);
        return ApiResponse.success();
    }
}
