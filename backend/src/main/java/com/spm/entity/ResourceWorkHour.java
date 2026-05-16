package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资源工时实体
 */
@Data
@TableName("resource_work_hour")
public class ResourceWorkHour implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** 用户ID */
    private Long userId;

    /** 任务ID */
    private Long taskId;

    /** 工作日期 */
    private LocalDate workDate;

    /** 工时数 */
    private BigDecimal workHours;

    /** 工作描述 */
    private String description;

    /** 加班工时 */
    private BigDecimal overtimeHours;

    /** 用户姓名（非数据库字段） */
    @TableField(exist = false)
    private String userName;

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
