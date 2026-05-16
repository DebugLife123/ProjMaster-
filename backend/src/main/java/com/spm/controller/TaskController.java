package com.spm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.common.ApiResponse;
import com.spm.common.PageResult;
import com.spm.dto.TaskQuery;
import com.spm.entity.Task;
import com.spm.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Task", description = "任务管理")
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    @Operation(summary = "分页查询任务列表")
    public ApiResponse<PageResult<Task>> list(TaskQuery query) {
        IPage<Task> page = taskService.listTasks(query);
        return ApiResponse.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取任务")
    public ApiResponse<Task> getById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        return ApiResponse.success(task);
    }

    @GetMapping("/project/{projectId}")
    @Operation(summary = "获取项目任务（甘特图）")
    public ApiResponse<List<Task>> getProjectTasks(@PathVariable Long projectId) {
        List<Task> tasks = taskService.getProjectTasks(projectId);
        return ApiResponse.success(tasks);
    }

    @PostMapping
    @Operation(summary = "创建任务")
    public ApiResponse<Void> createTask(@Valid @RequestBody Task task) {
        taskService.createTask(task);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新任务")
    public ApiResponse<Void> updateTask(@PathVariable Long id, @RequestBody Task task) {
        taskService.updateTask(id, task);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除任务")
    public ApiResponse<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/progress")
    @Operation(summary = "更新任务进度")
    public ApiResponse<Void> updateProgress(@PathVariable Long id, @RequestParam Integer progress) {
        taskService.updateProgress(id, progress);
        return ApiResponse.success();
    }

    @GetMapping("/overdue/{projectId}")
    @Operation(summary = "获取逾期任务")
    public ApiResponse<List<Task>> getOverdueTasks(@PathVariable Long projectId) {
        List<Task> tasks = taskService.getOverdueTasks(projectId);
        return ApiResponse.success(tasks);
    }

    @GetMapping("/stats/{projectId}")
    @Operation(summary = "获取任务统计数据")
    public ApiResponse<List<Map<String, Object>>> getTaskStats(@PathVariable Long projectId) {
        List<Map<String, Object>> stats = taskService.getTaskStats(projectId);
        return ApiResponse.success(stats);
    }

    @GetMapping("/{id}/children")
    @Operation(summary = "获取子任务")
    public ApiResponse<List<Task>> getChildTasks(@PathVariable Long id) {
        List<Task> children = taskService.getChildTasks(id);
        return ApiResponse.success(children);
    }
}
