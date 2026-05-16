package com.spm.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spm.common.BusinessException;
import com.spm.dto.RequirementQuery;
import com.spm.entity.Project;
import com.spm.entity.Requirement;
import com.spm.entity.RequirementChange;
import com.spm.entity.SysUser;
import com.spm.mapper.ProjectMapper;
import com.spm.mapper.RequirementChangeMapper;
import com.spm.mapper.RequirementMapper;
import com.spm.mapper.SysUserMapper;
import com.spm.service.RequirementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RequirementServiceImpl implements RequirementService {

    private final RequirementMapper requirementMapper;
    private final RequirementChangeMapper changeMapper;
    private final SysUserMapper sysUserMapper;
    private final ProjectMapper projectMapper;

    @Override
    public IPage<Requirement> listRequirements(RequirementQuery query) {
        Page<Requirement> pageParam = new Page<>(query.getPage(), query.getPageSize());
        return requirementMapper.selectPageWithRelations(
                pageParam, query.getProjectId(), query.getStatus(),
                query.getPriority(), query.getAssigneeId(), query.getKeyword());
    }

    @Override
    public Requirement getRequirementById(Long id) {
        Requirement req = requirementMapper.selectById(id);
        if (req == null) {
            throw new BusinessException("requirement not found");
        }
        // 填充项目名称
        if (req.getProjectId() != null) {
            Project project = projectMapper.selectById(req.getProjectId());
            if (project != null) {
                req.setProjectName(project.getProjectName());
            }
        }
        // 填充提出人姓名和负责人姓名
        if (req.getProposerId() != null) {
            SysUser proposer = sysUserMapper.selectById(req.getProposerId());
            if (proposer != null) {
                req.setProposerName(proposer.getRealName());
            }
        }
        if (req.getAssigneeId() != null) {
            SysUser assignee = sysUserMapper.selectById(req.getAssigneeId());
            if (assignee != null) {
                req.setAssigneeName(assignee.getRealName());
            }
        }
        return req;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRequirement(Requirement requirement) {
        requirement.setReqCode(generateReqCode());
        if (requirement.getStatus() == null) {
            requirement.setStatus(0);
        }
        requirementMapper.insert(requirement);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRequirement(Long id, Requirement requirement) {
        Requirement existing = requirementMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("requirement not found");
        }
        requirement.setId(id);
        requirementMapper.updateById(requirement);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRequirement(Long id) {
        Requirement existing = requirementMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("requirement not found");
        }
        requirementMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewRequirement(Long id, Integer result, String comment) {
        Requirement requirement = requirementMapper.selectById(id);
        if (requirement == null) {
            throw new BusinessException("requirement not found");
        }

        // result: 1=通过, 2=拒绝
        if (result == 1) {
            // 通过 -- 推进状态
            if (requirement.getStatus() == 0) {
                requirement.setStatus(1); // 待评审 -> 已评审
            } else if (requirement.getStatus() == 1) {
                requirement.setStatus(2); // 已评审 -> 开发中
            }
            requirement.setReviewResult(1); // 通过
        } else {
            // 拒绝
            if (requirement.getStatus() == 0) {
                requirement.setStatus(6); // 待评审 -> 已拒绝
            } else if (requirement.getStatus() == 1) {
                requirement.setStatus(0); // 已评审 -> 回到待评审
            }
            requirement.setReviewResult(0); // 拒绝
        }
        requirement.setReviewComment(comment);
        requirementMapper.updateById(requirement);
    }

    @Override
    public List<RequirementChange> getChanges(Long requirementId) {
        LambdaQueryWrapper<RequirementChange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RequirementChange::getRequirementId, requirementId)
                .orderByDesc(RequirementChange::getCreateTime);
        return changeMapper.selectList(wrapper);
    }

    @Override
    public List<Map<String, Object>> getRequirementStats(Long projectId) {
        return requirementMapper.selectStatsByProject(projectId);
    }

    /**
     * 生成需求编号，如 REQ-20260514-0001。
     */
    private String generateReqCode() {
        String datePrefix = "REQ-" + DateUtil.format(DateUtil.date(LocalDate.now()), DatePattern.PURE_DATE_FORMAT);
        LambdaQueryWrapper<Requirement> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Requirement::getReqCode, datePrefix);
        wrapper.orderByDesc(Requirement::getId);
        wrapper.last("LIMIT 1");
        List<Requirement> last = requirementMapper.selectList(wrapper);
        int seq = 1;
        if (!last.isEmpty()) {
            String code = last.get(0).getReqCode();
            seq = Integer.parseInt(code.substring(code.length() - 4)) + 1;
        }
        return datePrefix + "-" + String.format("%04d", seq);
    }
}
