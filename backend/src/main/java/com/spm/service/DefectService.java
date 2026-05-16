package com.spm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.dto.DefectQuery;
import com.spm.entity.Defect;

import java.util.List;
import java.util.Map;

public interface DefectService {

    IPage<Defect> listDefects(DefectQuery query);

    Defect getDefectById(Long id);

    void createDefect(Defect defect);

    void updateDefect(Long id, Defect defect);

    void deleteDefect(Long id);

    void updateStatus(Long id, Integer newStatus, Map<String, Object> params);

    List<Map<String, Object>> getDefectStats(Long projectId);
}
