package com.pms.report.vo;

import lombok.Data;

@Data
public class ProjectProgressVO {
    private Integer total;
    private Integer notStarted;
    private Integer inProgress;
    private Integer completed;
    private Integer suspended;
    private Double completionRate;
}
