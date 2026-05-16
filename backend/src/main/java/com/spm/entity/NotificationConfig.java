package com.spm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;

/**
 * 通知配置实体
 */
@Data
@TableName("notification_config")
public class NotificationConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 项目ID */
    private Long projectId;

    /** 通知方式：系统/邮件/企微/钉钉 */
    private String notifyType;

    /** 事件类型 */
    private String eventType;

    /** 是否启用：0=禁用，1=启用 */
    private Integer enabled;
}
