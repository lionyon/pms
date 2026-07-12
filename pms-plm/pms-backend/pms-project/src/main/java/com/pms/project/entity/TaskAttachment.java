package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_task_attachment")
public class TaskAttachment extends BaseEntity {
    private Long taskId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
}