package com.spm.service;

import com.spm.entity.Comment;

import java.util.List;

public interface CommentService {

    List<Comment> getComments(String entityType, Long entityId);

    void addComment(Comment comment);

    Comment getCommentById(Long id);

    void deleteComment(Long id);
}
