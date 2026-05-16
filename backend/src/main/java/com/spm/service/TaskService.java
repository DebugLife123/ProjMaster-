package com.spm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.dto.TaskQuery;
import com.spm.entity.Task;

import java.util.List;
import java.util.Map;

public interface TaskService {

    IPage<Task> listTasks(TaskQuery query);

    Task getTaskById(Long id);

    void createTask(Task task);

    void updateTask(Long id, Task task);

    void deleteTask(Long id);

    List<Task> getProjectTasks(Long projectId);

    void updateProgress(Long id, Integer progress);

    List<Task> getOverdueTasks(Long projectId);

    List<Map<String, Object>> getTaskStats(Long projectId);

    List<Task> getChildTasks(Long parentId);
}
