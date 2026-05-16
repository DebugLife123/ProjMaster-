package com.spm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spm.common.BusinessException;
import com.spm.entity.Message;
import com.spm.mapper.MessageMapper;
import com.spm.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;

    @Override
    public IPage<Message> getMessages(Long receiverId, String type, long page, long pageSize) {
        Page<Message> pageParam = new Page<>(page, pageSize);
        return messageMapper.selectByReceiverId(pageParam, receiverId, type, null);
    }

    @Override
    public Integer getUnreadCount(Long receiverId) {
        return messageMapper.selectUnreadCount(receiverId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(Message message) {
        if (message.getReceiverId() == null) {
            throw new BusinessException("receiver id is required");
        }
        if (message.getTitle() == null || message.getTitle().isEmpty()) {
            throw new BusinessException("message title is required");
        }
        message.setIsRead(0);
        messageMapper.insert(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        Message message = messageMapper.selectById(id);
        if (message == null) {
            throw new BusinessException("message not found");
        }
        message.setIsRead(1);
        message.setReadTime(LocalDateTime.now());
        messageMapper.updateById(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long receiverId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, receiverId)
                .eq(Message::getIsRead, 0);

        Message update = new Message();
        update.setIsRead(1);
        update.setReadTime(LocalDateTime.now());

        messageMapper.update(update, wrapper);
    }

    @Override
    public List<Map<String, Object>> getConversations(Long userId) {
        return messageMapper.selectConversations(userId);
    }

    @Override
    public IPage<Message> getConversationMessages(Long userId, Long peerId, long page, long pageSize) {
        Page<Message> pageParam = new Page<>(page, pageSize);
        return messageMapper.selectConversationMessages(pageParam, userId, peerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Message sendChatMessage(Long senderId, Long receiverId, String content) {
        if (receiverId == null) {
            throw new BusinessException("receiver is required");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException("message content is required");
        }
        Message msg = new Message();
        msg.setType("chat");
        msg.setSenderId(senderId);
        msg.setReceiverId(receiverId);
        msg.setTitle("");
        msg.setContent(content.trim());
        msg.setIsRead(0);
        messageMapper.insert(msg);
        return msg;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markPeerMessagesAsRead(Long receiverId, Long peerId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, receiverId)
                .eq(Message::getSenderId, peerId)
                .eq(Message::getType, "chat")
                .eq(Message::getIsRead, 0);

        Message update = new Message();
        update.setIsRead(1);
        update.setReadTime(LocalDateTime.now());

        messageMapper.update(update, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChatMessage(Long messageId, Long userId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException("message not found");
        }
        if (!"chat".equals(message.getType())) {
            throw new BusinessException("can only delete chat messages");
        }
        if (!message.getSenderId().equals(userId)) {
            throw new BusinessException("can only delete your own messages");
        }
        messageMapper.deleteById(messageId);
    }
}
