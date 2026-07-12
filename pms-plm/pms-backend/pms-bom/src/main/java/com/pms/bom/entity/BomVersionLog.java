package com.pms.bom.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_bom_version_log")
public class BomVersionLog extends BaseEntity {
    private Long bomId;
    private String fromVersion;
    private String toVersion;
    private String changeType;
    private String changeDescription;
    private String operatorName;
}