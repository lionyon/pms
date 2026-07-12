package com.pms.report.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MyTaskVO {
    private Long id;
    private String taskName;
    private String projectName;
    private String status;
    private Integer priority;
    private LocalDateTime dueDate;
    private String assigneeName;
}
