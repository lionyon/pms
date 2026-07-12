package com.pms.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notification")
public class SysNotification extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String title;
    private String content;
    private Integer readStatus;
    private String notificationType;
    private Long relatedId;
}