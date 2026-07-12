package com.pms.sample.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_sample_merge")
public class SampleMerge extends BaseEntity {
    private String mergeCode;
    private String mergeName;
    private String mergeType;
    private String sourceSampleIds;
    private String sourceSampleCodes;
    private Long targetSampleId;
    private String targetSampleCode;
    private Integer sourceCount;
    private String status;
    private String remark;
}