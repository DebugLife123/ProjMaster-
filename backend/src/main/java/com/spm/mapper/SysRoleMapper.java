package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.spm.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    List<Long> selectPermissionIdsByRoleId(@Param("roleId") Long roleId);
}
