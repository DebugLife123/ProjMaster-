package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 需求实体
 */
@Data
@TableName("requirement")
public class Requirement implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** 需求编号，如 REQ-2024XXXX */
    private String reqCode;

    /** 需求标题 */
    private String title;

    /** 需求描述 */
    private String description;

    /** 类别：functional/non-functional/optimization */
    private String category;

    /** 优先级 */
    private String priority;

    /** 状态：0=待评审，1=已评审，2=开发中，3=测试中，4=已完成，5=已关闭，6=已拒绝 */
    private Integer status;

    /** 版本号 */
    private String version;

    /** 需求来源 */
    private String source;

    /** 提出人ID */
    private Long proposerId;

    /** 负责人ID */
    private Long assigneeId;

    /** 评审人ID */
    private Long reviewerId;

    /** 评审结果：0=拒绝，1=通过 */
    private Integer reviewResult;

    /** 评审意见 */
    private String reviewComment;

    /** 负责人姓名（非数据库字段） */
    @TableField(exist = false)
    private String assigneeName;

    /** 提出人姓名（非数据库字段） */
    @TableField(exist = false)
    private String proposerName;

    /** 项目名称（非数据库字段） */
    @TableField(exist = false)
    private String projectName;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除标识：0=未删除，1=已删除 */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
