package com.pms.quality.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CapaVO {

    private Long id;
    private String capaCode;
    private Long ncrId;
    private String ncrCode;
    private String actionType;
    private String description;
    private String rootCause;
    private String correctiveAction;
    private String preventiveAction;
    private String responsiblePerson;
    private String status;
    private LocalDate planDate;
    private LocalDate completeDate;
    private String verificationResult;
    private String verifier;
    private LocalDate verificationDate;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}