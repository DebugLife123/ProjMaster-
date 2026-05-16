package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 项目里程碑实体
 */
@Data
@TableName("project_milestone")
public class ProjectMilestone implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** 里程碑名称 */
    private String name;

    /** 里程碑描述 */
    private String description;

    /** 计划完成日期 */
    private LocalDate planDate;

    /** 实际完成日期 */
    private LocalDate actualDate;

    /** 状态：0=未开始，1=进行中，2=已完成，3=已延期 */
    private Integer status;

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
