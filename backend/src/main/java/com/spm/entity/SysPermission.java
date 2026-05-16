package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统权限实体
 */
@Data
@TableName("sys_permission")
public class SysPermission implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父级权限ID */
    private Long parentId;

    /** 权限名称 */
    private String name;

    /** 权限编码 */
    private String permission;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 图标 */
    private String icon;

    /** 类型：0=菜单，1=按钮 */
    private Integer type;

    /** 排序 */
    private Integer sort;

    /** 是否可见 */
    private Integer visible;

    /** 状态：0=启用，1=禁用 */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 子权限列表（树形结构，非数据库字段） */
    @TableField(exist = false)
    private List<SysPermission> children;

    /** 逻辑删除标识：0=未删除，1=已删除 */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
