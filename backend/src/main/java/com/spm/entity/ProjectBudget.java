package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 项目预算实体
 */
@Data
@TableName("project_budget")
public class ProjectBudget implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** 预算类型：人力/设备/软件/其他 */
    private String budgetType;

    /** 计划金额 */
    private BigDecimal plannedAmount;

    /** 实际金额 */
    private BigDecimal actualAmount;

    /** 预算描述 */
    private String description;

    /** 审批文件ID（关联file_record表） */
    private Long approvalFileId;

    /** 审批文件名称（非数据库字段） */
    @TableField(exist = false)
    private String approvalFileName;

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
