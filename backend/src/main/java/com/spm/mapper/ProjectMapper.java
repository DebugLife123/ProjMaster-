package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.Project;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface ProjectMapper extends BaseMapper<Project> {

    IPage<Project> selectPageWithManager(IPage<Project> page, @Param("status") Integer status,
                                         @Param("type") String type, @Param("keyword") String keyword);

    List<Map<String, Object>> selectDashboardStats();
}
