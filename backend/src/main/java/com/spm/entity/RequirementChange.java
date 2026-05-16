package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 需求变更记录实体
 */
@Data
@TableName("requirement_change")
public class RequirementChange implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 需求ID */
    private Long requirementId;

    /** 变更类型 */
    private String changeType;

    /** 变更内容 */
    private String content;

    /** 旧版本号 */
    private String oldVersion;

    /** 新版本号 */
    private String newVersion;

    /** 操作人ID */
    private Long operatorId;

    /** 变更原因 */
    private String reason;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
