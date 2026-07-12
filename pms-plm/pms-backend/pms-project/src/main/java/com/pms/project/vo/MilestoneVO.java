package com.pms.project.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class MilestoneVO {
    private Long id;
    private Long projectId;
    private String milestoneCode;
    private String milestoneName;
    private String milestoneType;
    private Integer seqNo;
    private LocalDate plannedDate;
    private LocalDate actualDate;
    private String status;
    private String remark;
    private LocalDateTime createTime;
}