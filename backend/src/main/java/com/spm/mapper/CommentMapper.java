package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.spm.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
