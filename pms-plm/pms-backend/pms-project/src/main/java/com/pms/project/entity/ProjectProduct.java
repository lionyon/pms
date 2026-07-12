package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_project_product")
public class ProjectProduct extends BaseEntity {
    private Long projectId;
    private Long productId;
    private String productName;
    private String productCode;
    private String remark;
}