package com.pms.project.vo;

import lombok.Data;

@Data
public class MilestoneStatVO {
    private Long projectId;
    private Integer total;
    private Integer completed;
    private Integer pending;
    private Double completionRate;
}