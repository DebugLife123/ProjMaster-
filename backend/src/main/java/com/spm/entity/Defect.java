package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 缺陷实体
 */
@Data
@TableName("defect")
public class Defect implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** 缺陷编号，如 BUG-2024XXXX */
    private String defectCode;

    /** 缺陷标题 */
    private String title;

    /** 缺陷描述 */
    private String description;

    /** 严重程度：critical/major/minor/trivial */
    private String severity;

    /** 优先级 */
    private String priority;

    /** 状态：0=待处理，1=修复中，2=验证中，3=已关闭 */
    private Integer status;

    /** 类型：功能/界面/性能/安全/兼容性 */
    private String type;

    /** 提交人ID */
    private Long submitterId;

    /** 指派人ID */
    private Long assigneeId;

    /** 验证人ID */
    private Long verifierId;

    /** 发现版本 */
    private String foundVersion;

    /** 修复版本 */
    private String fixedVersion;

    /** 发生模块 */
    private String happenModule;

    /** 根因分析 */
    private String rootCause;

    /** 解决方案 */
    private String solution;

    /** 负责人姓名（非数据库字段） */
    @TableField(exist = false)
    private String assigneeName;

    /** 提交人姓名（非数据库字段） */
    @TableField(exist = false)
    private String submitterName;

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
