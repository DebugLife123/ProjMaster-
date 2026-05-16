package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息实体
 */
@Data
@TableName("message")
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 消息标题 */
    private String title;

    /** 消息内容 */
    private String content;

    /** 消息类型：系统通知/任务提醒/需求变更/缺陷指派 */
    private String type;

    /** 接收人ID */
    private Long receiverId;

    /** 发送人ID */
    private Long senderId;

    /** 关联实体类型 */
    private String entityType;

    /** 关联实体ID */
    private Long entityId;

    /** 是否已读：0=未读，1=已读 */
    private Integer isRead;

    /** 阅读时间 */
    private LocalDateTime readTime;

    /** 发送人姓名（非数据库字段） */
    @TableField(exist = false)
    private String senderName;

    /** 发送人头像（非数据库字段） */
    @TableField(exist = false)
    private String senderAvatar;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 逻辑删除标识：0=未删除，1=已删除 */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
