package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评论实体
 */
@Data
@TableName("comment")
public class Comment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 评论内容 */
    private String content;

    /** 关联实体类型：requirement/task/defect */
    private String entityType;

    /** 关联实体ID */
    private Long entityId;

    /** 评论用户ID */
    private Long userId;

    /** 回复目标评论ID */
    private Long parentId;

    /** 评论用户姓名（非数据库字段） */
    @TableField(exist = false)
    private String userName;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 逻辑删除标识：0=未删除，1=已删除 */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
