package com.spm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.dto.ProjectQuery;
import com.spm.entity.Project;
import com.spm.entity.ProjectMember;
import com.spm.entity.ProjectMilestone;

import java.util.List;

public interface ProjectService {

    IPage<Project> listProjects(ProjectQuery query);

    Project getProjectById(Long id);

    void createProject(Project project);

    void updateProject(Long id, Project project);

    void deleteProject(Long id);

    void archiveProject(Long id);

    List<Project> listByUserId(Long userId);

    // 成员
    void addMember(ProjectMember member);

    void removeMember(Long id);

    List<ProjectMember> getMembers(Long projectId);

    // 里程碑
    List<ProjectMilestone> getMilestones(Long projectId);

    void addMilestone(ProjectMilestone milestone);

    void updateMilestone(Long id, ProjectMilestone milestone);

    void deleteMilestone(Long id);
}
