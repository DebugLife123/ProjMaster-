package com.spm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spm.common.BusinessException;
import com.spm.entity.Comment;
import com.spm.mapper.CommentMapper;
import com.spm.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;

    @Override
    public List<Comment> getComments(String entityType, Long entityId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getEntityType, entityType)
                .eq(Comment::getEntityId, entityId)
                .orderByAsc(Comment::getCreateTime);
        return commentMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addComment(Comment comment) {
        if (comment.getContent() == null || comment.getContent().isEmpty()) {
            throw new BusinessException("comment content is required");
        }
        if (comment.getEntityType() == null || comment.getEntityId() == null) {
            throw new BusinessException("entity type and id are required");
        }
        if (comment.getUserId() == null) {
            throw new BusinessException("user id is required");
        }
        commentMapper.insert(comment);
    }

    @Override
    public Comment getCommentById(Long id) {
        return commentMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException("comment not found");
        }
        commentMapper.deleteById(id);
    }
}
