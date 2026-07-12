package com.pms.sample.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AnalysisReportVO {
    private Long id;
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
    private LocalDateTime createTime;
    private String createBy;
}