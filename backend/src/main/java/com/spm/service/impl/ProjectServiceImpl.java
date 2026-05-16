package com.spm.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spm.common.BusinessException;
import com.spm.dto.ProjectQuery;
import com.spm.entity.Project;
import com.spm.entity.ProjectMember;
import com.spm.entity.ProjectMilestone;
import com.spm.entity.SysUser;
import com.spm.mapper.ProjectMapper;
import com.spm.mapper.ProjectMemberMapper;
import com.spm.mapper.ProjectMilestoneMapper;
import com.spm.mapper.SysUserMapper;
import com.spm.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;
    private final ProjectMemberMapper memberMapper;
    private final ProjectMilestoneMapper milestoneMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public IPage<Project> listProjects(ProjectQuery query) {
        Page<Project> pageParam = new Page<>(query.getPage(), query.getPageSize());
        IPage<Project> page = projectMapper.selectPageWithManager(
                pageParam, query.getStatus(), query.getType(), query.getKeyword());
        autoUpdateStatusByDate(page.getRecords());
        return page;
    }

    @Override
    public Project getProjectById(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException("project not found");
        }
        // 填充项目经理姓名
        if (project.getManagerId() != null) {
            SysUser manager = sysUserMapper.selectById(project.getManagerId());
            if (manager != null) {
                project.setManagerName(manager.getRealName());
            }
        }
        autoUpdateStatusByDate(List.of(project));
        return project;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createProject(Project project) {
        project.setProjectCode(generateProjectCode());
        // 默认状态为0（立项）
        if (project.getStatus() == null) {
            project.setStatus(0);
        }
        projectMapper.insert(project);

        // 自动将项目经理添加为项目成员
        if (project.getManagerId() != null) {
            LambdaQueryWrapper<ProjectMember> check = new LambdaQueryWrapper<>();
            check.eq(ProjectMember::getProjectId, project.getId())
                    .eq(ProjectMember::getUserId, project.getManagerId());
            if (memberMapper.selectCount(check) == 0) {
                ProjectMember pm = new ProjectMember();
                pm.setProjectId(project.getId());
                pm.setUserId(project.getManagerId());
                pm.setRole("manager");
                memberMapper.insert(pm);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProject(Long id, Project project) {
        Project existing = projectMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("project not found");
        }
        project.setId(id);
        projectMapper.updateById(project);

        // 项目经理变更时自动将新经理添加为项目成员
        Long newManagerId = project.getManagerId();
        if (newManagerId != null && !newManagerId.equals(existing.getManagerId())) {
            LambdaQueryWrapper<ProjectMember> check = new LambdaQueryWrapper<>();
            check.eq(ProjectMember::getProjectId, id)
                    .eq(ProjectMember::getUserId, newManagerId);
            if (memberMapper.selectCount(check) == 0) {
                ProjectMember pm = new ProjectMember();
                pm.setProjectId(id);
                pm.setUserId(newManagerId);
                pm.setRole("manager");
                memberMapper.insert(pm);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProject(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException("project not found");
        }
        projectMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveProject(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException("project not found");
        }
        project.setStatus(4);
        project.setActualEndDate(LocalDate.now());
        projectMapper.updateById(project);
    }

    @Override
    public List<Project> listByUserId(Long userId) {
        LambdaQueryWrapper<ProjectMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ProjectMember::getUserId, userId);
        List<ProjectMember> members = memberMapper.selectList(memberWrapper);

        List<Long> projectIds = members.stream()
                .map(ProjectMember::getProjectId)
                .distinct()
                .toList();

        if (projectIds.isEmpty()) {
            return List.of();
        }

        LambdaQueryWrapper<Project> projectWrapper = new LambdaQueryWrapper<>();
        projectWrapper.in(Project::getId, projectIds);
        projectWrapper.orderByDesc(Project::getCreateTime);
        List<Project> projects = projectMapper.selectList(projectWrapper);
        autoUpdateStatusByDate(projects);
        return projects;
    }

    // ===== 成员 =====

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMember(ProjectMember member) {
        // 检查重复添加成员
        LambdaQueryWrapper<ProjectMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectMember::getProjectId, member.getProjectId())
                .eq(ProjectMember::getUserId, member.getUserId());
        if (memberMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("user is already a member of this project");
        }
        memberMapper.insert(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long id) {
        ProjectMember member = memberMapper.selectById(id);
        if (member == null) {
            throw new BusinessException("project member not found");
        }
        memberMapper.deleteById(id);
    }

    @Override
    public List<ProjectMember> getMembers(Long projectId) {
        LambdaQueryWrapper<ProjectMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectMember::getProjectId, projectId);
        List<ProjectMember> members = memberMapper.selectList(wrapper);
        // 填充用户名
        for (ProjectMember m : members) {
            SysUser user = sysUserMapper.selectById(m.getUserId());
            if (user != null) {
                m.setUserName(user.getRealName());
            }
        }
        return members;
    }

    // ===== 里程碑 =====

    @Override
    public List<ProjectMilestone> getMilestones(Long projectId) {
        LambdaQueryWrapper<ProjectMilestone> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectMilestone::getProjectId, projectId)
                .orderByAsc(ProjectMilestone::getPlanDate);
        return milestoneMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMilestone(ProjectMilestone milestone) {
        if (milestone.getStatus() == null) {
            milestone.setStatus(0);
        }
        milestoneMapper.insert(milestone);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMilestone(Long id, ProjectMilestone milestone) {
        ProjectMilestone existing = milestoneMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("milestone not found");
        }
        milestone.setId(id);
        milestoneMapper.updateById(milestone);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMilestone(Long id) {
        ProjectMilestone milestone = milestoneMapper.selectById(id);
        if (milestone == null) {
            throw new BusinessException("milestone not found");
        }
        milestoneMapper.deleteById(id);
    }

    /**
     * 当当前日期在计划日期范围内时，自动将项目状态更新为进行中。
     */
    private void autoUpdateStatusByDate(List<Project> projects) {
        if (projects == null || projects.isEmpty()) return;
        LocalDate today = LocalDate.now();
        for (Project project : projects) {
            // 仅自动从0（立项）转换到1（进行中）
            if (project.getStatus() != null && project.getStatus() == 0
                    && project.getStartDate() != null) {
                if (!today.isBefore(project.getStartDate())) {
                    project.setStatus(1);
                    // 将变更持久化到数据库
                    Project update = new Project();
                    update.setId(project.getId());
                    update.setStatus(1);
                    projectMapper.updateById(update);
                }
            }
        }
    }

    /**
     * 生成唯一的项目编号，如 PRJ-20260514-0001。
     */
    private String generateProjectCode() {
        String datePrefix = "PRJ-" + DateUtil.format(DateUtil.date(LocalDate.now()), DatePattern.PURE_DATE_FORMAT);
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Project::getProjectCode, datePrefix);
        wrapper.orderByDesc(Project::getId);
        wrapper.last("LIMIT 1");
        List<Project> last = projectMapper.selectList(wrapper);
        int seq = 1;
        if (!last.isEmpty()) {
            String code = last.get(0).getProjectCode();
            seq = Integer.parseInt(code.substring(code.length() - 4)) + 1;
        }
        return datePrefix + "-" + String.format("%04d", seq);
    }
}
