package com.spm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.dto.RequirementQuery;
import com.spm.entity.Requirement;
import com.spm.entity.RequirementChange;

import java.util.List;
import java.util.Map;

public interface RequirementService {

    IPage<Requirement> listRequirements(RequirementQuery query);

    Requirement getRequirementById(Long id);

    void createRequirement(Requirement requirement);

    void updateRequirement(Long id, Requirement requirement);

    void deleteRequirement(Long id);

    void reviewRequirement(Long id, Integer result, String comment);

    List<RequirementChange> getChanges(Long requirementId);

    List<Map<String, Object>> getRequirementStats(Long projectId);
}
