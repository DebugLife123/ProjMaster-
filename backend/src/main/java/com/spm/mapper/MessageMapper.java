package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    Integer selectUnreadCount(@Param("receiverId") Long receiverId);

    IPage<Message> selectByReceiverId(IPage<Message> page, @Param("receiverId") Long receiverId,
                                      @Param("type") String type, @Param("isRead") Integer isRead);

    List<Map<String, Object>> selectConversations(@Param("userId") Long userId);

    IPage<Message> selectConversationMessages(IPage<Message> page,
                                              @Param("userId") Long userId,
                                              @Param("peerId") Long peerId);
}
