package com.spm.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spm.common.BusinessException;
import com.spm.dto.DefectQuery;
import com.spm.entity.Defect;
import com.spm.entity.Project;
import com.spm.entity.SysUser;
import com.spm.mapper.DefectMapper;
import com.spm.mapper.ProjectMapper;
import com.spm.mapper.SysUserMapper;
import com.spm.service.DefectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DefectServiceImpl implements DefectService {

    private final DefectMapper defectMapper;
    private final ProjectMapper projectMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public IPage<Defect> listDefects(DefectQuery query) {
        Page<Defect> pageParam = new Page<>(query.getPage(), query.getPageSize());
        return defectMapper.selectPageWithRelations(
                pageParam, query.getProjectId(), query.getStatus(),
                query.getSeverity(), query.getAssigneeId(), query.getPriority(), query.getKeyword());
    }

    @Override
    public Defect getDefectById(Long id) {
        Defect defect = defectMapper.selectById(id);
        if (defect == null) {
            throw new BusinessException("defect not found");
        }
        // 填充项目名称
        if (defect.getProjectId() != null) {
            Project project = projectMapper.selectById(defect.getProjectId());
            if (project != null) {
                defect.setProjectName(project.getProjectName());
            }
        }
        // 填充提交人姓名
        if (defect.getSubmitterId() != null) {
            SysUser submitter = sysUserMapper.selectById(defect.getSubmitterId());
            if (submitter != null) {
                defect.setSubmitterName(submitter.getRealName());
            }
        }
        // 填充负责人姓名
        if (defect.getAssigneeId() != null) {
            SysUser assignee = sysUserMapper.selectById(defect.getAssigneeId());
            if (assignee != null) {
                defect.setAssigneeName(assignee.getRealName());
            }
        }
        return defect;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDefect(Defect defect) {
        defect.setDefectCode(generateDefectCode());
        if (defect.getStatus() == null) {
            defect.setStatus(0);
        }
        defectMapper.insert(defect);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDefect(Long id, Defect defect) {
        Defect existing = defectMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("defect not found");
        }
        defect.setId(id);
        defectMapper.updateById(defect);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDefect(Long id) {
        Defect existing = defectMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("defect not found");
        }
        defectMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer newStatus, Map<String, Object> params) {
        Defect defect = defectMapper.selectById(id);
        if (defect == null) {
            throw new BusinessException("defect not found");
        }
        defect.setStatus(newStatus);
        defectMapper.updateById(defect);
    }

    @Override
    public List<Map<String, Object>> getDefectStats(Long projectId) {
        return defectMapper.selectStatsByProject(projectId);
    }

    /**
     * 生成缺陷编号，如 BUG-20260514-0001。
     */
    private String generateDefectCode() {
        String datePrefix = "BUG-" + DateUtil.format(DateUtil.date(LocalDate.now()), DatePattern.PURE_DATE_FORMAT);
        LambdaQueryWrapper<Defect> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Defect::getDefectCode, datePrefix);
        wrapper.orderByDesc(Defect::getId);
        wrapper.last("LIMIT 1");
        List<Defect> last = defectMapper.selectList(wrapper);
        int seq = 1;
        if (!last.isEmpty()) {
            String code = last.get(0).getDefectCode();
            seq = Integer.parseInt(code.substring(code.length() - 4)) + 1;
        }
        return datePrefix + "-" + String.format("%04d", seq);
    }
}
