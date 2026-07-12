package com.pms.quality.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class NcrVO {

    private Long id;
    private String ncrCode;
    private String ncrType;
    private String source;
    private String sourceId;
    private String productCode;
    private String productName;
    private String defectDescription;
    private String severity;
    private String rootCause;
    private String disposition;
    private String responsiblePerson;
    private String status;
    private String handler;
    private LocalDate createDate;
    private LocalDate dueDate;
    private LocalDate closeDate;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}