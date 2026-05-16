package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    IPage<OperationLog> selectPageWithFilter(IPage<OperationLog> page, @Param("username") String username,
                                             @Param("module") String module, @Param("status") Integer status,
                                             @Param("startDate") String startDate, @Param("endDate") String endDate);
}
