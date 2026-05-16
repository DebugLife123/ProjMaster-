package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.Defect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface DefectMapper extends BaseMapper<Defect> {

    IPage<Defect> selectPageWithRelations(IPage<Defect> page, @Param("projectId") Long projectId,
                                          @Param("status") Integer status, @Param("severity") String severity,
                                          @Param("assigneeId") Long assigneeId, @Param("priority") String priority,
                                          @Param("keyword") String keyword);

    List<Map<String, Object>> selectStatsByProject(@Param("projectId") Long projectId);
}
