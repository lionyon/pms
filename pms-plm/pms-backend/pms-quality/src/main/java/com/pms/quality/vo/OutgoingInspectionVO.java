package com.pms.quality.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class OutgoingInspectionVO {

    private Long id;
    private String inspectionCode;
    private String productCode;
    private String productName;
    private String customerName;
    private Integer batchQuantity;
    private Integer sampleQuantity;
    private Integer qualifiedQuantity;
    private Integer defectiveQuantity;
    private String inspectionResult;
    private String inspector;
    private LocalDate inspectionDate;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}