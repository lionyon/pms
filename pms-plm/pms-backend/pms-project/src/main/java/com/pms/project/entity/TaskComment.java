package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_task_comment")
public class TaskComment extends BaseEntity {
    private Long taskId;
    private String content;
    private Long userId;
    private String userName;
    private Long replyTo;
    private String replyToName;
}