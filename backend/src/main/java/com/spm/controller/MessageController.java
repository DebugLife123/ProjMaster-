package com.spm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.common.ApiResponse;
import com.spm.common.PageParam;
import com.spm.common.PageResult;
import com.spm.entity.Message;
import com.spm.security.JwtUserDetails;
import com.spm.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Tag(name = "Message", description = "消息管理")
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    @Operation(summary = "分页获取消息")
    public ApiResponse<PageResult<Message>> getMessages(PageParam pageParam,
                                                         @RequestParam(required = false) String type) {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        IPage<Message> page = messageService.getMessages(user.getId(), type, pageParam.getPage(), pageParam.getPageSize());
        return ApiResponse.success(PageResult.of(page));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "获取未读消息数")
    public ApiResponse<Integer> getUnreadCount() {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        int count = messageService.getUnreadCount(user.getId());
        return ApiResponse.success(count);
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "标记消息为已读")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return ApiResponse.success();
    }

    @PutMapping("/read-all")
    @Operation(summary = "标记全部消息为已读")
    public ApiResponse<Void> markAllAsRead() {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        messageService.markAllAsRead(user.getId());
        return ApiResponse.success();
    }

    @PostMapping("/send")
    @Operation(summary = "发送消息")
    public ApiResponse<Void> sendMessage(@Valid @RequestBody Message message) {
        messageService.sendMessage(message);
        return ApiResponse.success();
    }

    // ===== 协作/聊天 =====

    @GetMapping("/conversations")
    @Operation(summary = "获取当前用户会话列表")
    public ApiResponse<List<Map<String, Object>>> getConversations() {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<Map<String, Object>> conversations = messageService.getConversations(user.getId());
        return ApiResponse.success(conversations);
    }

    @GetMapping("/conversations/{peerId}")
    @Operation(summary = "获取与指定用户的聊天记录")
    public ApiResponse<PageResult<Message>> getConversationMessages(
            @PathVariable Long peerId, PageParam pageParam) {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        IPage<Message> page = messageService.getConversationMessages(
                user.getId(), peerId, pageParam.getPage(), pageParam.getPageSize());
        // 标记来自此联系人的聊天消息为已读
        messageService.markPeerMessagesAsRead(user.getId(), peerId);
        return ApiResponse.success(PageResult.of(page));
    }

    @PostMapping("/chat")
    @Operation(summary = "发送聊天消息给其他用户")
    public ApiResponse<Message> sendChatMessage(@RequestBody Map<String, Object> body) {
        JwtUserDetails sender = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long receiverId = body.get("receiverId") != null
                ? Long.valueOf(body.get("receiverId").toString()) : null;
        String content = body.get("content") != null ? body.get("content").toString() : "";
        Message msg = messageService.sendChatMessage(sender.getId(), receiverId, content);
        return ApiResponse.success(msg);
    }

    @DeleteMapping("/chat/{id}")
    @Operation(summary = "删除自己的聊天消息")
    public ApiResponse<Void> deleteChatMessage(@PathVariable Long id) {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        messageService.deleteChatMessage(id, user.getId());
        return ApiResponse.success();
    }
}
