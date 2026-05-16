package com.spm.controller;

import com.spm.common.ApiResponse;
import com.spm.entity.Comment;
import com.spm.security.JwtUserDetails;
import com.spm.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Tag(name = "Comment", description = "评论管理")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/{entityType}/{entityId}")
    @Operation(summary = "根据实体获取评论")
    public ApiResponse<List<Comment>> getComments(@PathVariable String entityType,
                                                   @PathVariable Long entityId) {
        List<Comment> comments = commentService.getComments(entityType, entityId);
        return ApiResponse.success(comments);
    }

    @PostMapping
    @Operation(summary = "添加评论")
    public ApiResponse<Void> addComment(@Valid @RequestBody Comment comment) {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        comment.setUserId(user.getId());
        commentService.addComment(comment);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除评论")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Comment existing = commentService.getCommentById(id);
        if (existing != null && !Objects.equals(existing.getUserId(), user.getId())) {
            return ApiResponse.forbidden();
        }
        commentService.deleteComment(id);
        return ApiResponse.success();
    }
}
