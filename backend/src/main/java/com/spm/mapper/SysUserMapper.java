package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    IPage<SysUser> selectPageWithRole(IPage<SysUser> page, @Param("username") String username,
                                      @Param("realName") String realName, @Param("status") Integer status);

    SysUser selectByUsername(@Param("username") String username);
}
