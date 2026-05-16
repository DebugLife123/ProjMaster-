package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 项目实体
 */
@Data
@TableName("project")
public class Project implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目编号 */
    private String projectCode;

    /** 项目名称 */
    private String projectName;

    /** 项目描述 */
    private String description;

    /** 项目类型：agile/waterfall */
    private String projectType;

    /** 状态：0=立项，1=进行中，2=暂停，3=已完成，4=已归档 */
    private Integer status;

    /** 优先级 */
    private String priority;

    /** 计划开始日期 */
    private LocalDate startDate;

    /** 计划结束日期 */
    private LocalDate endDate;

    /** 实际结束日期 */
    private LocalDate actualEndDate;

    /** 预算 */
    private BigDecimal budget;

    /** 项目经理ID */
    private Long managerId;

    /** 创建人 */
    private Long createBy;

    /** 项目经理姓名（非数据库字段） */
    @TableField(exist = false)
    private String managerName;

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
