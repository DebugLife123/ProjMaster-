package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 任务实体
 */
@Data
@TableName("task")
public class Task implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** WBS父级ID */
    private Long parentId;

    /** 任务编号 */
    private String taskCode;

    /** 任务名称 */
    private String taskName;

    /** 任务描述 */
    private String description;

    /** 类型：task/bug/improvement */
    private String type;

    /** 优先级：P0/P1/P2/P3 */
    private String priority;

    /** 状态：0=待办，1=进行中，2=已完成，3=已关闭，4=已取消 */
    private Integer status;

    /** 负责人ID */
    private Long assigneeId;

    /** 报告人ID */
    private Long reporterId;

    /** 计划开始日期 */
    private LocalDate planStartDate;

    /** 计划结束日期 */
    private LocalDate planEndDate;

    /** 实际开始日期 */
    private LocalDate actualStartDate;

    /** 实际结束日期 */
    private LocalDate actualEndDate;

    /** 预估工时（小时） */
    private BigDecimal estimatedHours;

    /** 实际工时（小时） */
    private BigDecimal actualHours;

    /** 进度百分比 */
    private Integer progress;

    /** WBS编码 */
    private String wbsCode;

    /** 排序 */
    private Integer sort;

    /** 负责人姓名（非数据库字段） */
    @TableField(exist = false)
    private String assigneeName;

    /** 报告人姓名（非数据库字段） */
    @TableField(exist = false)
    private String reporterName;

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
