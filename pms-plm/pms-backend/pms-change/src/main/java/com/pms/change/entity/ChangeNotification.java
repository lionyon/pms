package com.pms.change.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_change_notification")
public class ChangeNotification {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long changeId;
    private String recipient;
    private String notifyType;
    private String notifyContent;
    private Boolean isRead;
    private LocalDateTime readTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}