package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_project_template")
public class ProjectTemplate extends BaseEntity {
    private String templateName;
    private String templateType;
    private String description;
    private Integer status;
}