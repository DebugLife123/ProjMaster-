package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件记录实体
 */
@Data
@TableName("file_record")
public class FileRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 文件名称（存储名） */
    private String fileName;

    /** 文件原始名称 */
    private String originalName;

    /** 文件说明 */
    private String description;

    /** 文件存储路径 */
    private String filePath;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 文件类型 */
    private String fileType;

    /** 关联实体类型 */
    private String entityType;

    /** 关联实体ID */
    private Long entityId;

    /** 上传人ID */
    private Long uploadBy;

    /** 上传人姓名（非数据库字段） */
    @TableField(exist = false)
    private String uploadByName;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 逻辑删除标识：0=未删除，1=已删除 */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
