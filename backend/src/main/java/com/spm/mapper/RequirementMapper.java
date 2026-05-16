package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.Requirement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface RequirementMapper extends BaseMapper<Requirement> {

    IPage<Requirement> selectPageWithRelations(IPage<Requirement> page, @Param("projectId") Long projectId,
                                               @Param("status") Integer status, @Param("priority") String priority,
                                               @Param("assigneeId") Long assigneeId, @Param("keyword") String keyword);

    List<Map<String, Object>> selectStatsByProject(@Param("projectId") Long projectId);
}
