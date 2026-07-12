package com.pms.project.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class MilestoneDTO {
    private Long id;
    private Long projectId;
    private String milestoneName;
    private String milestoneType;
    private Integer seqNo;
    private LocalDate plannedDate;
    private LocalDate actualDate;
    private String status;
    private String remark;
}