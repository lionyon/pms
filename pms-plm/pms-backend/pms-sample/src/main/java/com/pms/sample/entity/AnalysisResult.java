package com.pms.sample.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_analysis_result")
public class AnalysisResult extends BaseEntity {
    private Long analysisId;
    private Long sampleId;
    private String sampleCode;
    private String sampleName;
    private BigDecimal labL;
    private BigDecimal labA;
    private BigDecimal labB;
    private BigDecimal deltaL;
    private BigDecimal deltaA;
    private BigDecimal deltaB;
    private BigDecimal deltaE;
    private String result;
    private Long groupId;
}