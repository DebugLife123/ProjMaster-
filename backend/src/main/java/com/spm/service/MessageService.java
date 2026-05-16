package com.spm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.Message;

import java.util.List;
import java.util.Map;

public interface MessageService {

    IPage<Message> getMessages(Long receiverId, String type, long page, long pageSize);

    Integer getUnreadCount(Long receiverId);

    void sendMessage(Message message);

    void markAsRead(Long id);

    void markAllAsRead(Long receiverId);

    List<Map<String, Object>> getConversations(Long userId);

    IPage<Message> getConversationMessages(Long userId, Long peerId, long page, long pageSize);

    Message sendChatMessage(Long senderId, Long receiverId, String content);

    void markPeerMessagesAsRead(Long receiverId, Long peerId);

    void deleteChatMessage(Long messageId, Long userId);
}
