package com.pms.sample.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_analysis_config")
public class AnalysisConfig extends BaseEntity {
    private String configName;
    private String configType;
    private BigDecimal toleranceL;
    private BigDecimal toleranceA;
    private BigDecimal toleranceB;
    private BigDecimal toleranceDeltaE;
    private String lightSource;
    private String observer;
    private String remark;
    private Integer status;
}