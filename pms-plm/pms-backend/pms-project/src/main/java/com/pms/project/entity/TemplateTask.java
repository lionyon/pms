package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_template_task")
public class TemplateTask extends BaseEntity {
    private Long templateId;
    private Long parentId;
    private String taskName;
    private String taskType;
    private Integer sortOrder;
    private Integer estimatedHours;
    private String description;
    private Integer level;
}