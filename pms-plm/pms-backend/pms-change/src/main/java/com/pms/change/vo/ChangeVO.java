package com.pms.change.vo;

import com.pms.change.entity.ChangeAffected;
import com.pms.change.entity.ChangeApproval;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChangeVO {

    private Long id;
    private String changeCode;
    private String changeType;
    private String title;
    private String description;
    private String reason;
    private String status;
    private String applicant;
    private LocalDate applyDate;
    private String processInstanceId;
    private String currentApprover;
    private LocalDate implementDate;
    private String implementResult;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<ChangeAffected> affectedItems;
    private List<ChangeApproval> approvals;
}