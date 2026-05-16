package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    IPage<Task> selectPageWithUser(IPage<Task> page, @Param("projectId") Long projectId,
                                   @Param("status") Integer status, @Param("assigneeId") Long assigneeId,
                                   @Param("priority") String priority, @Param("keyword") String keyword);

    List<Task> selectByProjectId(@Param("projectId") Long projectId);

    List<Map<String, Object>> selectTaskStats(@Param("projectId") Long projectId);

    List<Task> selectOverdueTasks(@Param("projectId") Long projectId, @Param("assigneeId") Long assigneeId);
}
