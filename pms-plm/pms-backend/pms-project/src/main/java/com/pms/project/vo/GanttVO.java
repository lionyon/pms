package com.pms.project.vo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class GanttVO {
    private Long taskId;
    private String taskName;
    private Long parentId;
    private String assigneeName;
    private String status;
    private Double progress;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer duration;
    private Integer level;
    private Integer sortOrder;
}