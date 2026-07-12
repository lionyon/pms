package com.pms.sample.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_analysis_report")
public class AnalysisReport extends BaseEntity {
    private String reportCode;
    private String reportName;
    private String analysisType;
    private Long configId;
    private String configName;
    private Integer totalSamples;
    private Integer totalGroups;
    private String resultSummary;
    private String reportPath;
    private LocalDateTime analysisTime;
    private String status;
}