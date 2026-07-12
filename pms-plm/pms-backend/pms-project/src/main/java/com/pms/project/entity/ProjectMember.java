package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_project_member")
public class ProjectMember extends BaseEntity {
    private Long projectId;
    private Long userId;
    private String userName;
    private String role;
    private String department;
    private String remark;
}