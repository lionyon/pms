package com.pms.report.vo;

import lombok.Data;

@Data
public class QualityStatisticsVO {
    private Integer totalInspections;
    private Integer passed;
    private Integer failed;
    private Integer pending;
    private Double passRate;
}
