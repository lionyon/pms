package com.pms.bom.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_bom_compare_result")
public class BomCompareResult extends BaseEntity {
    private Long compareId;
    private Long sourceBomId;
    private Long targetBomId;
    private String sourceVersion;
    private String targetVersion;
    private Long itemId;
    private String partCode;
    private String partName;
    private String changeType;
    private String sourceValue;
    private String targetValue;
    private String remark;
}