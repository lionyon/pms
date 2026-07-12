package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_task_log")
public class TaskLog extends BaseEntity {
    private Long taskId;
    private String action;
    private String field;
    private String oldValue;
    private String newValue;
    private Long operatorId;
    private String operatorName;
    private String remark;
}